/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, inject, input, OnInit, output, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Fieldset } from 'primeng/fieldset';
import { Panel } from 'primeng/panel';
import { UserCardComponent } from '../../../../shared/components/util/user-card/user-card.component';
import { RoleService } from '../../../../core/services/auth/roles/role.service';
import { Task } from '../../../../types/domain/task/task';
import { ButtonDirective } from 'primeng/button';
import { TeamListQuery } from '../../../../api/services/team/query/team-list-query';
import { TeamSortField } from '../../../../api/services/team/query/team-sort-rule';
import { SortDirection } from '../../../../types/sort-direction';
import {
  FormBuilder,
  FormControl,
  FormGroup,
  FormsModule,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { Select } from 'primeng/select';
import { MessageService } from 'primeng/api';
import { Textarea } from 'primeng/textarea';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { RequestService } from '../../../../api/services/request/request.service';
import { TaskService } from '../../../../api/services/task/task.service';
import { Team } from '../../../../types/domain/team/team';
import { TeamService } from '../../../../api/services/team/team.service';
import { TaskStatus } from '../../../../types/domain/task/task-status';
import { ErrorType } from '../../../../types/error-type';
import { BannerComponent } from '../../../../shared/components/util/banner/banner.component';

interface TaskRequestForm {
  message: FormControl<string>;
  teamId: FormControl<string>;
}

interface TaskUpdateForm {
  title: FormControl<string>;
  statement: FormControl<string | null>;
  drafted: FormControl<boolean | null>;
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
    BannerComponent,
  ],
  templateUrl: './task-detail.component.html',
  styleUrl: './task-detail.component.css',
})
export class TaskDetailComponent implements OnInit {
  // inputs & outputs
  public readonly task = input<Task | undefined>(undefined);
  taskChange = output<Task | undefined>();
  spaceId = input<string | undefined>(undefined);
  teams = signal<Team[]>([]);
  taskRequestForm: FormGroup<TaskRequestForm>;
  readonly rolesService = inject(RoleService);
  // task update
  protected readonly taskUpdateFormVisible = signal(false);
  protected readonly taskTitleMaxLength = TaskService.titleMaxLength;
  protected readonly taskStatementMaxLength = TaskService.statementMaxLength;
  // task requesting
  protected readonly userCanRequestTask = computed(
    () => this.task()?.capabilities?.canRequest.value,
  );
  protected readonly userCannotRequestTaskDueToMissingVerifiedTeamWhereLeader = computed(() =>
    this.task()?.capabilities?.canRequest.denialReasons?.some(
      reason =>
        reason.type === ErrorType.TaskAssignmentRequestableOnlyByLeaderOfVerifiedAndUnassignedTeam,
    ),
  );
  protected readonly MaterialSymbol = MaterialSymbol;
  private readonly taskUpdateForm: FormGroup<TaskUpdateForm>;
  private readonly taskUpdateFormSubmitted = signal(false);
  private readonly tasksService = inject(TaskService);
  private readonly teamsService = inject(TeamService);
  private readonly requestService = inject(RequestService);
  private readonly fb = inject(FormBuilder);
  private readonly messageService = inject(MessageService);
  private teamsQuery: TeamListQuery = {};

  constructor() {
    this.taskUpdateForm = this.fb.group({
      title: this.fb.control(this.task()?.title ?? '', {
        nonNullable: true,
        validators: [Validators.required, Validators.maxLength(this.taskTitleMaxLength)],
      }),
      statement: ['', Validators.maxLength(this.taskStatementMaxLength)],
      drafted: this.task()?.status === TaskStatus.Drafted,
    });
    this.taskRequestForm = this.fb.nonNullable.group({
      message: ['', Validators.required],
      teamId: ['', Validators.required],
    });
    this.teamsQuery = {
      userIsLeader: true,
      verified: true,
      spaceIdIn: [this.spaceId() ?? ''],
      sortRules: [
        {
          sortField: TeamSortField.LastActiveAt,
          sortDirection: SortDirection.Desc,
        },
      ],
    };
  }

  showTaskUpdateForm() {
    this.taskUpdateForm.reset({
      title: this.task()?.title ?? '',
      statement: this.task()?.statement ?? '',
      drafted: this.task()?.status === TaskStatus.Drafted,
    });
    this.taskUpdateFormVisible.set(true);
  }

  resetTaskUpdateForm() {
    this.taskUpdateFormVisible.set(false);
    this.taskUpdateForm.reset();
    this.taskUpdateFormSubmitted.set(false);
  }

  updateTask() {
    const taskId = this.task()?.id;
    if (taskId !== undefined) {
      if (this.taskUpdateForm.valid) {
        this.tasksService
          .updateTask(taskId, {
            title: this.taskUpdateForm.controls.title.value,
            statement: this.taskUpdateForm.controls.statement.value ?? undefined,
            status: this.taskUpdateForm.controls.drafted.value
              ? TaskStatus.Drafted
              : TaskStatus.Unassigned,
          })
          .subscribe(task => {
            this.taskChange.emit(task);
            this.taskUpdateFormVisible.set(false);
            this.taskUpdateForm.reset({
              title: task.title,
              statement: task.statement,
              drafted: task.status === TaskStatus.Drafted,
            });
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Task updated',
            });
          });
      }
    }
  }

  ngOnInit(): void {
    // FIXME [maintainability] remove the commented out code (why here... load when needed)
    // this.loadMoreTeams();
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
              summary: 'Success',
              detail: 'Task requested',
            });
          });
      }
    }
  }

  // FIXME [maintainability] uncomment or remove this code
  // private loadMoreTeams() {
  //   this.teamsService.listTeams(this.teamsQuery).subscribe(teamsPage => {
  //     this.teams.update(teams => {
  //       teams.push(...(teamsPage.items ?? []));
  //       return teams;
  //     });
  //     this.teamsQuery.cursor = teamsPage.nextCursor;
  //   });
  // }
}
