/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject, input, OnInit, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Fieldset } from 'primeng/fieldset';
import { Panel } from 'primeng/panel';
import { UserCardComponent } from '../../../../../shared/components/user-card/user-card.component';
import { RolesService } from '../../../../../core/services/roles/roles.service';
import { Task } from '../../../../../shared/model/task/task';
import { ButtonDirective } from 'primeng/button';
import { TeamsService } from '../../../../../core/services/teams/teams.service';
import { TeamSummary } from '../../../../../shared/model/team/team-summary';
import { ListTeamsQuery } from '../../../../../shared/model/team/list-teams-query';
import { TeamSortField } from '../../../../../shared/model/team/team-sort-rule';
import { SortDirection } from '../../../../../shared/model/sort-direction';
import {
  FormControl,
  FormGroup,
  FormsModule,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { RequestsService } from '../../../../../core/services/requests/requests.service';
import { Select } from 'primeng/select';
import { MessageService } from 'primeng/api';
import { Textarea } from 'primeng/textarea';

interface TaskRequestForm {
  message: FormControl<string>;
  teamId: FormControl<string>;
}

@Component({
  selector: 'app-task-detail',
  imports: [
    DatePipe,
    Fieldset,
    Panel,
    UserCardComponent,
    ButtonDirective,
    FormsModule,
    Select,
    ReactiveFormsModule,
    Textarea,
  ],
  templateUrl: './task-detail.component.html',
  styleUrl: './task-detail.component.css',
})
export class TaskDetailComponent implements OnInit {
  task = input<Task | undefined>(undefined);
  spaceId = input.required<string>();
  teams = signal<TeamSummary[]>([]);
  taskRequestForm: FormGroup<TaskRequestForm>;
  readonly rolesService = inject(RolesService);
  private teamsQuery: ListTeamsQuery = {};
  private readonly teamsService = inject(TeamsService);
  private readonly requestService = inject(RequestsService);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly messageService = inject(MessageService);

  constructor() {
    this.taskRequestForm = this.fb.group({
      message: ['', Validators.required],
      teamId: ['', Validators.required],
    });
  }

  ngOnInit(): void {
    this.teamsQuery = {
      leader: true,
      verified: true,
      space_id_in: [this.spaceId()],
      sort: [
        {
          sortField: TeamSortField.LastActiveAt,
          sortDirection: SortDirection.Desc,
        },
      ],
    };
    this.loadMoreTeams();
  }

  private loadMoreTeams() {
    this.teamsService.listTeams(this.teamsQuery).subscribe(teamsPage => {
      this.teams.update(teams => {
        teams.push(...(teamsPage.data ?? []));
        return teams;
      });
      this.teamsQuery.cursor = teamsPage.nextCursor;
    });
  }

  requestTask() {
    const taskId = this.task()?.id;
    if (taskId !== undefined) {
      if (this.taskRequestForm.valid) {
        this.requestService
          .requestTaskAssignment({
            message: this.taskRequestForm.controls.message.value,
            taskId: taskId,
            teamId: this.taskRequestForm.controls.teamId.value,
          })
          .subscribe(() => {
            this.messageService.add({
              severity: 'success',
              summary: 'Task requested',
              detail: 'Successfully requested task',
            });
          });
      }
    }
  }
}
