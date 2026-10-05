/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { ConfirmationService } from 'primeng/api';
import { Label } from '../../../types/domain/label/label';
import { ReactiveFormsModule } from '@angular/forms';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { SortDirection } from '../../../types/sort-direction';
import { MaterialSymbol } from '../../../types/material-symbol';
import { map, Subject, switchMap, tap } from 'rxjs';
import { ActivatedRoute } from '@angular/router';
import { Splitter } from 'primeng/splitter';
import { LabelDetailView } from './label-detail/label-detail.view';
import { LabelTreeComponent } from './label-tree/label-tree.component';
import { emptyPage, Page, pageOf } from '../../../types/page';
import { ActiveSpaceStore } from '../../../core/stores/space/active-space.store';
import { LabelService } from '../../../api/services/label/label.service';
import { LabelSortField } from '../../../api/services/label/query/label-sort-rule';
import { LabelListOptionalField } from '../../../api/services/label/query/label-list-optional-field';
import { LabelCreationDialogComponent } from './label-creation-dialog/label-creation-dialog.component';
import { LabelUpdateDialogComponent } from './label-update-dialog/label-update-dialog.component';
import { SpaceLabelsStore } from './space-labels-store.service';

@Component({
  selector: 'app-space-labels',
  imports: [
    ConfirmDialogModule,
    ReactiveFormsModule,
    Splitter,
    LabelDetailView,
    LabelTreeComponent,
    LabelCreationDialogComponent,
    LabelUpdateDialogComponent,
  ],
  providers: [ConfirmationService],
  templateUrl: './space-labels.component.html',
  styleUrl: './space-labels.component.css',
})
export class SpaceLabelsComponent implements OnInit {
  protected readonly MaterialSymbol = MaterialSymbol;
  protected readonly initialLabelsPage = signal<Page<Label>>(emptyPage());
  // inter-component communication
  protected readonly labelCreatedSubject = new Subject<Label>();
  protected readonly labelMovedSubject = new Subject<{ oldLabel: Label; newLabel: Label }>();
  protected readonly labelDeletedSubject = new Subject<Label>();
  protected readonly userCanCreateLabels = computed(
    () => this.space()?.capabilities?.canCreateLabel?.value,
  );
  protected readonly selectedLabel = inject(SpaceLabelsStore).selectedLabel;
  protected readonly userCanModifySelectedLabel = computed(
    () =>
      this.selectedLabel()?.capabilities?.canChangeName ||
      this.selectedLabel()?.capabilities?.canChangeDescription ||
      this.selectedLabel()?.capabilities?.canChangeColor,
  );
  protected readonly labelCreationFormVisible = signal(false);
  protected readonly selectedLabelUpdateFormVisible = signal(false);
  private readonly labelService = inject(LabelService);
  private readonly route = inject(ActivatedRoute);
  private readonly activeSpaceStore = inject(ActiveSpaceStore);
  protected readonly space = this.activeSpaceStore.space;
  private readonly spaceLabelsStore = inject(SpaceLabelsStore);
  private readonly labelsSortRules = signal([
    {
      sortField: LabelSortField.Name,
      sortDirection: SortDirection.Asc,
    },
  ]);

  ngOnInit(): void {
    this.activeSpaceStore.requireFields(['canCreateLabel_capability']);
    this.spaceLabelsStore.initialize(
      this.labelsSortRules,
      this.space,
      this.labelCreatedSubject,
      this.labelMovedSubject,
      this.labelDeletedSubject,
    );
    this.route.url
      .pipe(
        map(urlSegments => {
          const labelName = urlSegments.at(0);
          if (urlSegments.length === 1 && labelName !== undefined) {
            return decodeURIComponent(labelName.toString());
          } else {
            return undefined;
          }
        }),
        switchMap(labelName => {
          const fieldsToInclude = [
            LabelListOptionalField.Children,
            LabelListOptionalField.Ancestors,
            LabelListOptionalField.AncestorChildren,
          ];
          if (labelName === undefined) {
            return this.spaceLabelsStore.getRootLabels(fieldsToInclude);
          } else {
            return this.spaceLabelsStore
              .getByName(labelName, fieldsToInclude)
              .pipe(map(label => (label === undefined ? emptyPage() : pageOf(label))));
          }
        }),
        tap(page => {
          this.initialLabelsPage.set(page);
        }),
      )
      .subscribe();
  }

  protected onLabelCreated(label: Label) {
    this.labelCreationFormVisible.set(false);
    this.labelCreatedSubject.next(label);
  }

  protected onLabelUpdated(oldLabel: Label, updatedLabel: Label) {
    this.selectedLabelUpdateFormVisible.set(false);
    this.labelMovedSubject.next({ oldLabel: oldLabel, newLabel: updatedLabel });
  }

  protected deleteSelectedLabel(): void {
    const selectedLabel = this.selectedLabel();
    if (selectedLabel === null) {
      console.warn('Selected label is not set');
    } else {
      this.labelService.deleteLabel(selectedLabel.id).subscribe(() => {
        this.labelDeletedSubject.next(selectedLabel);
      });
    }
  }
}
