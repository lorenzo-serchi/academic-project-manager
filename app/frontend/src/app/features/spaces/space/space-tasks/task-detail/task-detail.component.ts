/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, input } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Fieldset } from 'primeng/fieldset';
import { Panel } from 'primeng/panel';
import { UserCardComponent } from '../../../../../shared/components/user-card/user-card.component';
import { RolesService } from '../../../../../core/services/roles/roles.service';
import { Task } from '../../../../../shared/model/task/task';

@Component({
  selector: 'app-task-detail',
  imports: [DatePipe, Fieldset, Panel, UserCardComponent],
  templateUrl: './task-detail.component.html',
  styleUrl: './task-detail.component.css',
})
export class TaskDetailComponent {
  task = input<Task | undefined>(undefined);
  readonly rolesService = inject(RolesService);
}
