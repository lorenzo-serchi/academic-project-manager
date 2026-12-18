/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { TreeNode as PrimeNgTreeNode } from 'primeng/api';
import { signal } from '@angular/core';
import { Page } from '../page';
import { arrayInsert } from '../../util/array-utils';

export interface TreeNode<V> {
  id: string;
  name?: string;
  parentId: string | null;
  ancestors?: Page<TreeNode<V>>;
  childrenCount: number;
  children?: Page<TreeNode<V>>;
}

// FIXME [bug] this code is messy and likely riddled with bugs
export class Tree<V extends TreeNode<V>> {
  private readonly loadedNodes = new Set<string>();
  private readonly _nodes = signal<PrimeNgTreeNode<any>[]>([]);
  readonly nodes = this._nodes.asReadonly();
  private readonly comparator: (n1: PrimeNgTreeNode<V>, n2: PrimeNgTreeNode<V>) => number;

  private constructor(
    nodes: PrimeNgTreeNode<any>[],
    comparator: (n1: PrimeNgTreeNode<V>, n2: PrimeNgTreeNode<V>) => number,
  ) {
    this._nodes.set(nodes);
    this.comparator = comparator;
  }

  static emptyTree<V extends TreeNode<V>>(
    comparator: (n1: PrimeNgTreeNode<V>, n2: PrimeNgTreeNode<V>) => number,
  ): Tree<V> {
    return new Tree<V>([], comparator);
  }

  static fromNode<V extends TreeNode<V>>(
    node: TreeNode<V>,
    comparator: (n1: PrimeNgTreeNode<V>, n2: PrimeNgTreeNode<V>) => number,
  ): Tree<V> {
    let primeNgNode: PrimeNgTreeNode<V> = this.toPrimeNgTreeNode<V>(node);
    while (primeNgNode.parent !== undefined) {
      const primeNgChildren = primeNgNode.children;
      primeNgNode.expanded = primeNgChildren !== undefined && primeNgChildren.length > 0;
      primeNgNode = primeNgNode.parent;
    }
    return new Tree<V>([primeNgNode], comparator);
  }

  static fromPage<V extends TreeNode<V>>(
    page: Page<TreeNode<V>>,
    comparator: (n1: PrimeNgTreeNode<V>, n2: PrimeNgTreeNode<V>) => number,
  ) {
    const parentId = page.items.at(0)?.parentId;
    if (page.items.some(n => n.parentId !== parentId)) {
      throw new Error('Initial page of items must be children of the same item');
    }
    const nodes: PrimeNgTreeNode<any>[] = [];
    for (const node of page.items) {
      let startingNode = this.toPrimeNgTreeNode(node);
      while (startingNode.parent !== undefined) {
        const startingNodeChildren = startingNode.children;
        startingNode.expanded =
          startingNodeChildren !== undefined && startingNodeChildren.length > 0;
        startingNode = startingNode.parent;
      }
      nodes.push(startingNode);
    }
    if (page.nextCursor !== undefined) {
      nodes.push({
        type: 'load_more',
        data: { nextCursor: page.nextCursor, parentId: parentId },
      });
    }
    return new Tree<V>(nodes, comparator);
  }

  private static toPrimeNgTreeNode<V>(node: TreeNode<V>): PrimeNgTreeNode<V> {
    return this.toPrimeNgTreeNodeInternal(
      node,
      new Map<string, PrimeNgTreeNode<V>>(),
      node.ancestors,
    );
  }

  private static toPrimeNgTreeNodeInternal<V>(
    node: TreeNode<V>,
    convertedNodes: Map<string, PrimeNgTreeNode<any>>,
    ancestors?: Page<TreeNode<V>>,
  ): PrimeNgTreeNode<V> {
    if (convertedNodes.has(node.id)) {
      return convertedNodes.get(node.id)!;
    }

    // scaffold the basic fields...
    const primeNgNode: PrimeNgTreeNode<any> = {
      key: node.id,
      label: node.name,
      data: node,
      leaf: node.childrenCount === 0,
      // FIXME [bug] this is wrong...
      expanded: node.children !== undefined || node.childrenCount === 0,
      draggable: true,
    };
    // ... and set as converted
    convertedNodes.set(node.id, primeNgNode);

    // convert and set parent
    if (node.parentId === null) {
      primeNgNode.parent = undefined;
    } else {
      const convertedParent = convertedNodes.get(node.parentId);
      if (convertedParent !== undefined) {
        primeNgNode.parent = convertedParent;
      } else if (ancestors !== undefined) {
        const parent = ancestors.items.find(a => a.id === node.parentId);
        if (parent !== undefined) {
          primeNgNode.parent = this.toPrimeNgTreeNodeInternal(parent, convertedNodes, ancestors);
        } else {
          console.warn('Parent for node is not in ancestors list', node);
        }
      } else {
        console.warn('Node has parent, yet no ancestors are loaded', node);
      }
    }

    // convert children...
    if (node.childrenCount === 0) {
      primeNgNode.children = [];
    } else {
      const nodeChildren = node.children;
      if (nodeChildren !== undefined) {
        primeNgNode.children = [];
        for (const child of nodeChildren.items) {
          const convertedChild = convertedNodes.get(child.id);
          if (convertedChild !== undefined) {
            primeNgNode.children.push(convertedChild);
          } else {
            primeNgNode.children.push(
              this.toPrimeNgTreeNodeInternal(child, convertedNodes, ancestors),
            );
          }
        }

        // ... and insert a 'load_more' node if a cursor present
        if (nodeChildren.nextCursor !== undefined) {
          primeNgNode.children.push({
            type: 'load_more',
            data: { nextCursor: nodeChildren.nextCursor, parentId: node.id },
          });
        }
      }
    }

    return primeNgNode;
  }

  expandAncestors(primeNgNode: PrimeNgTreeNode<V>) {
    let parent: PrimeNgTreeNode<V> | undefined = primeNgNode;
    while (parent !== undefined) {
      parent.expanded = true;
      parent = parent.parent;
    }
    this._refreshNode(primeNgNode);
  }

  collapseDescendants(primeNgNode: PrimeNgTreeNode<V>) {
    const stack: PrimeNgTreeNode<V>[] = primeNgNode.children ?? [];
    while (stack.length > 0) {
      const node = stack.pop();
      if (node?.expanded) {
        node.expanded = false;
      }
      if (node?.children !== undefined) {
        stack.push(...node.children);
      }
    }
    this._refreshNode(primeNgNode);
  }

  addNextChildren(loadMoreNode: PrimeNgTreeNode, nextChildren: Page<TreeNode<V>>) {
    this._deleteNode(loadMoreNode.key!);
    const parentId = nextChildren.items.at(0)?.parentId;
    if (parentId === undefined || parentId === null) {
      throw new Error('cannot add children: no parent defined');
    }
    if (
      nextChildren.items.filter(c => c.parentId === parentId).length < nextChildren.items.length
    ) {
      throw new Error('cannot add children: some children have different parents');
    }

    const parent = this._findWithKey(parentId);
    if (!parent) {
      throw new Error('cannot add children: parent is not loaded');
    }
    const parentChildren: PrimeNgTreeNode[] = parent.children ?? [];
    const primeNgChildren = nextChildren.items.map(c => Tree.toPrimeNgTreeNode(c));
    parentChildren.push(...primeNgChildren);

    if (nextChildren.nextCursor !== undefined) {
      parentChildren.push({
        type: 'load_more',
        data: { nextCursor: nextChildren.nextCursor, parentId: parentId },
      });
    }
    for (const primeNgChild of primeNgChildren) {
      primeNgChild.parent = parent;
    }
    this._refreshNode(parent);
  }

  // FIXME [performance] inefficient for bulk adds...
  addNodes(n: TreeNode<V> | TreeNode<V>[]) {
    const nodes = Array.isArray(n) ? n : [n];
    for (const node of nodes) {
      const primeNgNode = Tree.toPrimeNgTreeNode(node);

      const parentNodeId = node.parentId;
      if (parentNodeId === null) {
        const i = this._nodes().findIndex(n => (n.key = primeNgNode.key));
        if (i === -1) {
          this._nodes.update(nodes => {
            arrayInsert(nodes, primeNgNode, this.comparator);
            return nodes;
          });
        } else {
          this._nodes.update(nodes => {
            nodes.splice(i, 1);
            arrayInsert(nodes, primeNgNode, this.comparator);
            return nodes;
          });
        }
      } else {
        // find the parent...
        const parentNode = this._findWithKey(parentNodeId);
        if (parentNode === undefined) {
          throw new Error('cannot add node to tree: parent of node is not present');
        }
        // ... and set it
        primeNgNode.parent = parentNode;

        // update the parent's children
        const parentNodeChildren = parentNode.children ?? [];
        const i = parentNodeChildren.findIndex(n => n.key === primeNgNode.key);
        if (i !== -1) {
          // node already exists -> remove...
          const existingPrimeNgNode = parentNodeChildren.at(i);
          parentNodeChildren.splice(i, 1);
          // ... keeping existing children...
          if (primeNgNode.children === undefined) {
            primeNgNode.children = existingPrimeNgNode?.children;
            for (const child of primeNgNode.children ?? []) {
              child.parent = primeNgNode;
            }
          }
          // ... and expanded state
          primeNgNode.expanded = existingPrimeNgNode?.expanded;
        }
        arrayInsert(parentNodeChildren, primeNgNode, this.comparator);
        parentNode.children = parentNodeChildren;

        // update the parent
        parentNode.leaf = false;
        parentNode.loading = false;
      }

      // refresh node & parent
      this._nodes.update(nodes => structuredClone(nodes));
      // this._refreshNode(primeNgNode);
      // this._refreshNode(parentNode);
    }
  }

  moveNode(oldNode: TreeNode<V>, updatedNode: TreeNode<V>, valueUpdater?: (v: V) => V) {
    // detach from old parent
    if (oldNode.parentId !== null && oldNode.parentId !== updatedNode.parentId) {
      const oldParent = this._findWithKey(oldNode.parentId);
      if (oldParent?.children) {
        const i = oldParent.children?.findIndex(n => n.key === oldNode.id);
        if (i !== -1) {
          oldParent.children.splice(i, 1);
        }
      }
    }
    this.addNodes(updatedNode);
    if (valueUpdater !== undefined) {
      this.updateDescendantsValues(updatedNode, valueUpdater);
    }
  }

  find(predicate: (node: PrimeNgTreeNode<V>) => boolean): PrimeNgTreeNode<V> | undefined {
    const nodes = this.findNodes(predicate);
    if (nodes.length > 1) {
      throw new Error('multiple nodes found');
    }
    return nodes.at(0) ?? undefined;
  }

  isDescendant(startingNode: PrimeNgTreeNode<V>, target: PrimeNgTreeNode<V>): boolean {
    const stack: PrimeNgTreeNode<V>[] = [...(startingNode.children ?? [])];
    while (stack.length > 0) {
      const child = stack.pop();
      if (child?.key === target.key!) {
        return true;
      }
      stack.push(...(child?.children ?? []));
    }
    return false;
  }

  findParent(id: string): PrimeNgTreeNode<V> | undefined {
    return this._findWithKey(id)?.parent;
  }

  deleteNode(id: string) {
    this._deleteNode(id);
  }

  public findWithKey(key: string): PrimeNgTreeNode<V> | undefined {
    return this._findWithKey(key);
  }

  public refreshNode(primeNgNode: PrimeNgTreeNode<V>) {
    this._refreshNode(primeNgNode);
  }

  private updateDescendantsValues(node: TreeNode<V>, valueUpdator: (v: V) => V) {
    const stack = this._findWithKey(node.id)?.children ?? [];
    while (stack.length > 0) {
      const child = stack.pop()!;
      // FIXME [maintainability]
      if (child.type !== 'load_more') {
        if (child.data) {
          valueUpdator(child.data);
        }
        stack.push(...(child.children ?? []));
      }
    }
  }

  private _deleteNode(id: string) {
    const primeNgNode = this._findWithKey(id);
    if (primeNgNode) {
      // remove node from parent's children
      const parent = primeNgNode.parent;
      if (parent !== undefined) {
        const parentChildren = parent.children;
        const nodeIndex = parentChildren?.findIndex(n => n.key === primeNgNode.key);
        if (parentChildren === undefined || nodeIndex == undefined || nodeIndex === -1) {
          throw new Error("inconsistent tree state: node is not included in parent's children");
        }
        parentChildren.splice(nodeIndex, 1);
        if (parentChildren.length === 0) {
          parent.leaf = true;
          parent.loading = false;
        }
        primeNgNode.parent = undefined;
        this._refreshNode(parent);
      }
    }
  }

  private findNodes(predicate: (node: PrimeNgTreeNode<V>) => boolean): PrimeNgTreeNode<V>[] {
    const stack: PrimeNgTreeNode<V>[] = [...this._nodes()];
    const results: PrimeNgTreeNode<V>[] = [];
    while (stack.length > 0) {
      const node = stack.pop();
      if (node !== undefined) {
        if (predicate(node)) {
          results.push(node);
        }
        if (node?.children !== undefined) {
          stack.push(...node.children);
        }
      }
    }
    return results;
  }

  private _findWithKey(key: string): PrimeNgTreeNode<V> | undefined {
    // FIXME [performance] use a hashmap
    return this.findNodes(node => node.key === key).at(0);
  }

  // FIXME [readability] check code & rename
  private _refreshNode(primeNgNode: PrimeNgTreeNode<V>) {
    // reattach children
    for (const child of primeNgNode.children ?? []) {
      child.parent = primeNgNode;
    }

    // reattach to parent
    const primeNgParent = primeNgNode.parent;
    const primeNgParentChildren = primeNgParent?.children;
    if (primeNgParentChildren !== undefined) {
      const i = primeNgParentChildren.findIndex(n => n.key === primeNgNode.key);
      if (i === -1) {
        arrayInsert(primeNgParentChildren, primeNgNode, this.comparator);
      } else {
        primeNgParentChildren.splice(i, 1, primeNgNode);
      }
    }

    this._nodes.update(nodes => structuredClone(nodes));
  }

  // TODO [maintainability] uncomment or remove commented code
  // constructor(
  //   values: T[],
  //   nodeMapper: (v: T) => TreeNode,
  //   parentKeyExtractor: (v: T) => string | undefined,
  //   isRoot: boolean,
  // ) {
  //   this.toTreeNode = nodeMapper;
  //   this.parentKeyExtractor = parentKeyExtractor;
  //   this.hasParent = !isRoot;
  //   if (this.hasParent) {
  //     this.root.set([{ type: 'parentLink' }]);
  //   }
  //   this.root.update(nodes => [...nodes, ...values.map<TreeNode>(v => this.toTreeNode(v))]);
  //   this.root.update(nodes => structuredClone(nodes));
  // }
  //
  // getParentKey(): string | null {
  //   return this.parentKeyExtractor(this.root().at(1)?.data) ?? null;
  // }
  //
  //
  // addNode(apiCall: Observable<T>, parentNode: TreeNode | null): Observable<T> {
  //   return apiCall.pipe(
  //     tap(v => {
  //       const node = this.toTreeNode(v);
  //       if (parentNode === null) {
  //         this.root.update(treeNodes => [treeNodes[0], node, ...treeNodes.slice(1)]);
  //       } else {
  //         parentNode = {
  //           ...parentNode,
  //           children: [
  //             {
  //               ...node,
  //               parent: parentNode,
  //             },
  //             ...(parentNode?.children ?? []),
  //           ],
  //           leaf: false,
  //           loading: false,
  //           expanded: true,
  //         };
  //         this.refreshNode(parentNode);
  //       }
  //     }),
  //   );
  // }
  //
  // private findSiblings(node: TreeNode): TreeNode[] {
  //   return this.findNodes(n => n.parent === node.parent);
  // }
  //
  //
  // public setGrandparentChildren(grandparentChildren: T[], isRoot: boolean) {
  //   const updatedRoot: TreeNode[] = [];
  //
  //   this.hasParent = !isRoot;
  //   if (this.hasParent) {
  //     updatedRoot.push({ type: 'parentLink' });
  //   }
  //
  //   // add new nodes
  //   updatedRoot.push(...grandparentChildren.map(v => this.toTreeNode(v)));
  //
  //   // append current tree to new one
  //   const node = this.root().at(1);
  //   if (node !== undefined) {
  //     const oldRootParent = updatedRoot.find(n => n.key === this.parentKeyExtractor(node.data));
  //     if (oldRootParent === undefined) {
  //       throw new Error('illegal state. Could not find parent in loaded grandparent children');
  //     }
  //     // FIXME [bug] potentially wrong assumption
  //     this.loadedNodes.add(oldRootParent.key!);
  //     this.root().splice(0, 1);
  //     oldRootParent.children = this.root();
  //     oldRootParent.expanded = true;
  //     for (const grandchild of this.root()) {
  //       grandchild.parent = oldRootParent;
  //     }
  //   }
  //
  //   // set new tree as current
  //   this.root.set(updatedRoot);
  // }
  //
  //
  // // FIXME [performance] remove inefficient... have a loading symbol instead...
  // public loadGrandchildren(node: TreeNode, loadWithIds: (ids: string[]) => Observable<T[]>) {
  //   const childrenNodes = node.children ?? [];
  //   if (childrenNodes.length > 0) {
  //     const childrenNodeIds = childrenNodes.map(n => n.key).filter(id => id !== undefined);
  //     loadWithIds(childrenNodeIds).subscribe(values => {
  //       const grandchildrenNodes = values.map(v => this.toTreeNode(v));
  //       for (const childNode of node.children ?? []) {
  //         childNode.children = grandchildrenNodes.filter(n => n.parent?.key === childNode.key);
  //       }
  //       this.root.update(treeNodes => structuredClone(treeNodes));
  //     });
  //   }
  // }
  //
  // public updateNode(key: string, v: T) {
  //   const node = this.findWithKey(key);
  //   if (node !== null) {
  //     node.data = this.toTreeNode(v);
  //     this.refreshNode(node);
  //   }
  // }
  //
  // // FIXME [maintainability] remove or uncomment this code
  // // updateNodeInTree(nodes: TreeNode[], key: string | undefined, updatedNode: TreeNode): TreeNode[] {
  // //   return nodes.map((n) => {
  // //     if (n.key === key) {
  // //       return updatedNode;
  // //     }
  // //     if (n.children) {
  // //       return { ...n, children: this.updateNodeInTree(n.children, key, updatedNode) };
  // //     }
  // //     return n;
  // //   });
  // // }
  //
}
