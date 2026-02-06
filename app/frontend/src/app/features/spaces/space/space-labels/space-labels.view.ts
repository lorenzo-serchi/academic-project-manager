/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, input, OnInit, signal } from '@angular/core';
import { OrganizationChartNodeSelectEvent } from 'primeng/organizationchart';
import { PrimeTemplate, TreeNode } from 'primeng/api';
import { LabelsService } from '../../../../core/services/labels/labels.service';
import { Splitter } from 'primeng/splitter';
import { LabelDetailView } from './label-detail/label-detail.view';
import { LabelSummary } from '../../../../shared/model/label/label-summary';
import { LabelField } from '../../../../shared/model/label/label-field';
import { Tree } from 'primeng/tree';
import { LabelComponent } from '../../../../shared/components/label/label.component';

@Component({
  selector: 'app-space-labels',
  imports: [Splitter, LabelDetailView, Tree, LabelComponent, PrimeTemplate],
  templateUrl: './space-labels.view.html',
  styleUrl: './space-labels.view.css',
})
export class SpaceLabelsView implements OnInit {
  selectedTreeNode: TreeNode | undefined;
  selectedLabel: LabelSummary | undefined;
  labels = input<LabelSummary[]>([]);
  labelTree = signal<TreeNode[]>([]);

  private readonly labelsService = inject(LabelsService);

  ngOnInit() {
    this.labelTree.set(this.labels().map<TreeNode>(label => this.toTreeNode(label)));
  }

  nodeSelected(event: OrganizationChartNodeSelectEvent) {
    this.selectedLabel = event.node.data;
  }

  nodeUnselected() {
    this.selectedLabel = undefined;
  }

  nodeExpanded(event: OrganizationChartNodeSelectEvent) {
    this.loadGrandchildren(event.node);
  }

  // FIXME [bug] this should load 'greatGrandchildren' instead, else it won't load them in unless
  // the tree node is collapsed and reopened
  // FIXME [performance] add a 'loaded' flag to avoid re-fetching everytime
  private loadGrandchildren(treeNode: TreeNode) {
    const childrenNodes = treeNode.children ?? [];
    if (childrenNodes.length > 0) {
      const childrenNodesIds = this.extractNodeIds(childrenNodes);
      this.labelsService
        .listLabels({
          id_in: childrenNodesIds,
          limit: LabelsService.maxLabelsInSpace,
          include: [LabelField.ChildrenLabels],
        })
        .subscribe(childrenLabelsPage => {
          const grandchildrenLabels = childrenLabelsPage.data.flatMap(
            childLabel => childLabel.childrenLabels ?? [],
          );
          for (const childNode of treeNode.children ?? []) {
            const grandchildrenNodes: TreeNode[] = grandchildrenLabels
              .filter(l => l.parentLabelId === childNode.key)
              .map(l => this.toTreeNode(l));
            childNode.children = grandchildrenNodes;
            // this.labelTree.update(tree => [...tree, ...grandchildrenNodes]);
          }
        });
    }
  }

  private extractNodeIds(treeNodes: TreeNode[]) {
    return treeNodes.map(treeNode => treeNode.key).filter(id => id !== undefined);
  }

  private toTreeNode(label: LabelSummary): TreeNode {
    return {
      key: label.id,
      label: label.name,
      children: label?.childrenLabels?.map(childLabel => this.toTreeNode(childLabel)) ?? [],
      data: label,
    };
  }
}
