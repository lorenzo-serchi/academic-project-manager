import { Component, computed, effect, inject, input, OnInit, output, signal } from '@angular/core';
import * as primeNgTree from 'primeng/tree';
import { MenuItem, PrimeTemplate, TreeNode as PrimeNgTreeNode } from 'primeng/api';
import { Label } from '../../../../types/domain/label/label';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { LabelsNavigatorService } from '../labels-navigator.service';
import { Page } from '../../../../types/page';
import { Subject } from 'rxjs';
import { ContextMenu } from 'primeng/contextmenu';
import { LabelComponent } from '../../../../shared/components/domain/label/label.component';
import { Button } from 'primeng/button';
import { ActiveSpaceStore } from '../../../../core/stores/space/active-space.store';
import { LabelFetchOptionalField } from '../../../../api/services/label/query/label-fetch-optional-field';
import { Tree } from '../../../../types/tree/tree';
import { Ripple } from 'primeng/ripple';
import { SpaceLabelsStore } from '../space-labels-store.service';

enum ContextualItemType {
  Edit,
  AddChildren,
  Delete,
}

@Component({
  selector: 'app-label-tree',
  imports: [primeNgTree.Tree, ContextMenu, LabelComponent, PrimeTemplate, Button, Ripple],
  templateUrl: './label-tree.component.html',
  styleUrl: './label-tree.component.css',
})
export class LabelTreeComponent implements OnInit {
  // inputs
  public readonly initialLabelsPage = input.required<Page<Label>>();
  public readonly labelCreated = input.required<Subject<Label>>();
  public readonly labelMoved = input.required<Subject<{ oldLabel: Label; newLabel: Label }>>();
  public readonly labelDeleted = input.required<Subject<Label>>();
  // outputs
  public readonly labelCreationRequested = output<void>();
  public readonly selectedLabelEditRequested = output<void>();
  public readonly selectedLabelDeletionRequested = output<void>();
  protected tree: Tree<Label> | undefined;
  protected readonly space = inject(ActiveSpaceStore).space;
  protected readonly MaterialSymbol = MaterialSymbol;
  // selection
  protected selectedNode: PrimeNgTreeNode | null = null;
  protected readonly contextMenuNode = signal<PrimeNgTreeNode | null>(null);
  protected allowedContextualMenuItems: MenuItem[] | null = null;
  protected readonly userCanCreateLabels = computed(
    () => this.space()?.capabilities?.canCreateLabel?.value,
  );
  private readonly labelsNavigatorService = inject(LabelsNavigatorService);
  private readonly spaceLabelsStore = inject(SpaceLabelsStore);
  private readonly availableContextualMenuItems: { menuItem: MenuItem; type: ContextualItemType }[];

  constructor() {
    this.availableContextualMenuItems = [
      {
        type: ContextualItemType.Edit,
        menuItem: {
          label: 'Edit',
          icon: MaterialSymbol.Edit,
          command: () => this.editLabel(),
        },
      },
      {
        type: ContextualItemType.AddChildren,
        menuItem: {
          label: 'Add Child',
          icon: MaterialSymbol.Add2,
          command: () => this.createLabel(),
        },
      },
      {
        type: ContextualItemType.Delete,
        menuItem: {
          label: 'Delete',
          icon: MaterialSymbol.Delete,
          command: () => this.deleteLabel(),
        },
      },
    ];

    effect(() => {
      const initialPage = this.initialLabelsPage();
      if (this.tree === undefined || initialPage.count !== 1) {
        this.tree = Tree.fromPage(initialPage, this.labelNameComparator);
      } else {
        const label = initialPage.items[0];
        const existingNode = this.tree.findWithKey(label.id);
        if (existingNode === undefined) {
          this.tree = Tree.fromPage(initialPage, this.labelNameComparator);
        } else {
          this.spaceLabelsStore.setSelectedLabel(label);
        }
      }
      const label = initialPage.items.at(0);
      if (label !== undefined && initialPage.count === 1) {
        this.spaceLabelsStore.setSelectedLabel(label);
      }
    });
    effect(() => {
      const selectedLabel = this.spaceLabelsStore.selectedLabel();
      if (selectedLabel === null) {
        this.selectedNode = null;
      } else {
        this.selectedNode = this.tree?.findWithKey(selectedLabel.id) ?? null;
        // FIXME [bug] the following commented out code causes an infinite loop
        // if (this.selectedNode) {
        //   this.tree?.expandAncestors(this.selectedNode);
        // }
      }
    });
  }

  ngOnInit(): void {
    this.labelCreated().subscribe(createdLabel => {
      this.tree?.addNodes(createdLabel);
      this.spaceLabelsStore.setSelectedLabel(createdLabel);
    });
    this.labelMoved().subscribe(({ oldLabel, newLabel }: { oldLabel: Label; newLabel: Label }) =>
      this.tree?.moveNode(oldLabel, newLabel),
    );
    this.labelDeleted().subscribe(deletedLabel => {
      const parent = this.tree?.findParent(deletedLabel.id)?.data;
      if (parent !== undefined) {
        this.spaceLabelsStore.setSelectedLabel(parent);
      }
      this.tree?.deleteNode(deletedLabel.id);
    });
  }

  protected createLabel(): void {
    this.labelCreationRequested.emit();
  }

  protected onNodeContextMenuSelect(event: primeNgTree.TreeNodeContextMenuSelectEvent): void {
    const node = event.node;
    const label = node.data as Label;
    this.spaceLabelsStore.setSelectedLabel(node.data);

    this.allowedContextualMenuItems = null;
    this.spaceLabelsStore.getCapabilitiesFor(label.id).subscribe(capabilities => {
      if (capabilities) {
        this.allowedContextualMenuItems = this.availableContextualMenuItems
          .filter(item => {
            switch (item.type) {
              case ContextualItemType.Edit:
                return (
                  capabilities.canChangeName ||
                  capabilities.canChangeDescription ||
                  capabilities.canChangeColor
                );
              case ContextualItemType.AddChildren:
                return capabilities.canAddChildren;
              case ContextualItemType.Delete:
                return capabilities.canDelete;
            }
          })
          .map(item => item.menuItem);
      }
      if (this.allowedContextualMenuItems?.length === 0) {
        this.allowedContextualMenuItems.push({
          icon: MaterialSymbol.Cancel,
          label: 'No actions available',
        });
      }
    });
    this.onNodeSelected(event);
  }

  protected onNodeSelected(event: primeNgTree.TreeNodeSelectEvent) {
    const node = event.node;
    if (node.type === 'load_more') {
      this.spaceLabelsStore.list(node.data.nextCursor, node.data.parentId).subscribe(labelsPage => {
        this.tree?.addNextChildren(node, labelsPage);
      });
    } else {
      const label = node.data as Label;
      this.spaceLabelsStore.setSelectedLabel(label);
      if (!node.expanded && label.childrenCount > 0) {
        node.expanded = true;
        this.tree?.refreshNode(node);
        this.onNodeExpandedInternal(node);
        this.spaceLabelsStore.setSelectedLabel(label);
      } else {
        this.labelsNavigatorService.navigateToLabel(label, this.space());
      }
    }
  }

  protected onNodeUnselected() {
    this.labelsNavigatorService.navigateHome(this.space());
    this.spaceLabelsStore.setSelectedLabel(null);
  }

  protected onNodeExpanded(event: primeNgTree.TreeNodeExpandEvent) {
    const node = event.node;
    this.onNodeExpandedInternal(node);
  }

  protected onNodeCollapse(event: primeNgTree.TreeNodeCollapseEvent) {
    const node = event.node;
    // FIXME [bug] possibly invalid assumption (key might be undefined)
    if (this.selectedNode !== null && this.tree?.isDescendant(node, this.selectedNode)) {
      this.spaceLabelsStore.setSelectedLabel(node.data);
      this.tree?.collapseDescendants(node);
    }
  }

  private readonly labelNameComparator: (n1: PrimeNgTreeNode, n2: PrimeNgTreeNode) => number = (
    n1,
    n2,
  ) => {
    const l1 = n1.data as Label;
    const l2 = n2.data as Label;
    if (l1.name < l2.name) return -1;
    else if (l1.name === l2.name) return 0;
    else return 1;
  };

  private editLabel(): void {
    this.selectedLabelEditRequested.emit();
  }

  private deleteLabel(): void {
    this.selectedLabelDeletionRequested.emit();
  }

  private onNodeExpandedInternal(node: PrimeNgTreeNode) {
    const label = node.data as Label;
    this.spaceLabelsStore
      .get(label.id, [
        LabelFetchOptionalField.Children,
        LabelFetchOptionalField.Ancestors,
        LabelFetchOptionalField.AncestorChildren,
      ])
      .subscribe(label => {
        if (label !== undefined) {
          this.labelsNavigatorService
            .navigateToLabel(label, this.space())
            .then(() => this.tree?.addNodes(label));
        }
      });
  }
}
