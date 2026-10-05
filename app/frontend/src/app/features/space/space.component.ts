/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, inject, OnInit, Signal } from '@angular/core';
import { TabsModule } from 'primeng/tabs';
import { ActivatedRoute, RouterOutlet } from '@angular/router';
import { Tooltip } from 'primeng/tooltip';
import { ButtonDirective, ButtonIcon } from 'primeng/button';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { MaterialSymbol } from '../../types/material-symbol';
import { TabsComponent } from '../../shared/components/util/tabs/tabs.component';
import { ChipComponent } from '../../shared/components/util/chip/chip.component';
import { MenuItem } from 'primeng/api';
import { ActiveSpaceStore } from '../../core/stores/space/active-space.store';
import { SpaceService } from '../../api/services/space/space.service';
import { SpaceSettingsDialogComponent } from './space-settings-dialog/space-settings-dialog.component';

@Component({
  selector: 'app-space',
  imports: [
    TabsModule,
    RouterOutlet,
    Tooltip,
    ReactiveFormsModule,
    FormsModule,
    ButtonIcon,
    TabsComponent,
    ChipComponent,
    SpaceSettingsDialogComponent,
    ButtonDirective,
  ],
  templateUrl: './space.component.html',
  styleUrl: './space.component.css',
})
export class SpaceComponent implements OnInit {
  protected readonly tabs: Signal<MenuItem[]>;
  protected readonly MaterialSymbol = MaterialSymbol;
  // space settings
  protected userCanViewSettings = computed(
    () =>
      this.space()?.capabilities?.canChangeName?.value ||
      this.space()?.capabilities?.canLock?.value ||
      this.space()?.capabilities?.canUnlock?.value ||
      this.space()?.capabilities?.canShow?.value ||
      this.space()?.capabilities?.canHide?.value ||
      this.space()?.capabilities?.canChangeAdvisorPassword?.value ||
      this.space()?.capabilities?.canChangeCandidatePassword?.value,
  );
  protected settingsVisible = false;
  private readonly spaceService = inject(SpaceService);
  private readonly activeSpaceStore = inject(ActiveSpaceStore);
  protected readonly space = this.activeSpaceStore.space;
  private readonly route = inject(ActivatedRoute);

  constructor() {
    this.tabs = computed(() => {
      const stats = this.space()?.statistics;
      return [
        {
          routerLink: 'home',
          icon: MaterialSymbol.Home,
          label: 'Home',
        },
        {
          routerLink: 'tasks',
          icon: MaterialSymbol.Task,
          label: 'Tasks',
          badge:
            stats?.tasks?.total !== undefined && stats.tasks.total > 0
              ? stats.tasks.total.toString()
              : undefined,
        },
        {
          routerLink: 'assignments',
          icon: MaterialSymbol.Assignment,
          label: 'Assignments',
          badge:
            stats?.assignments?.total !== undefined && stats.assignments.total > 0
              ? stats.assignments.total.toString()
              : undefined,
        },
        {
          routerLink: 'members',
          icon: MaterialSymbol.Group,
          label: 'Members',
          badge:
            stats?.members !== undefined && stats.members > 1
              ? stats.members.toString()
              : undefined,
        },
        {
          routerLink: 'teams',
          icon: MaterialSymbol.Groups,
          label: 'Teams',
          badge:
            stats?.teams?.total !== undefined && stats.teams.total > 0
              ? stats.teams.total.toString()
              : undefined,
        },
        {
          routerLink: 'labels',
          icon: MaterialSymbol.Sell,
          label: 'Labels',
          badge:
            stats?.labels !== undefined && stats.labels > 0 ? stats.labels.toString() : undefined,
        },
        {
          routerLink: 'faqs',
          icon: MaterialSymbol.Help,
          label: 'FAQ',
          badge:
            stats?.faqs?.total !== undefined && stats.faqs.total > 0
              ? stats.faqs.total.toString()
              : undefined,
        },
      ];
    });
  }

  ngOnInit(): void {
    const spaceId = this.route.snapshot.paramMap.get('id');
    if (spaceId === null) {
      console.error('Space identifier could not be obtained from current route');
    } else {
      this.spaceService
        .getSpace({
          id: spaceId,
          fetchOptions: {
            fieldsToInclude: [
              'organizer',
              'tasks_statistics',
              'assignments_statistics',
              'members_statistics',
              'teams_statistics',
              'labels_statistics',
              'faqs_statistics',
            ],
          },
        })
        .subscribe(space => {
          this.activeSpaceStore.set(space);
        });
    }
  }
}
