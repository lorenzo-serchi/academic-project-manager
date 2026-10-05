import { Component, computed, effect, inject, OnInit, signal, viewChild } from '@angular/core';
import { Task } from '../../../../types/domain/task/task';
import { ActivatedRoute } from '@angular/router';
import { Fieldset } from 'primeng/fieldset';
import { UserCardComponent } from '../../util/user-card/user-card.component';
import { LabelComponent } from '../label/label.component';
import { RelativeTimePipe } from '../../../pipes/relative-time.pipe';
import { Button } from 'primeng/button';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { InputText } from 'primeng/inputtext';
import { AutoFocus } from 'primeng/autofocus';
import { Popover } from 'primeng/popover';
import { Label } from '../../../../types/domain/label/label';
import { RequestComponent } from '../request/request.component';
import { AuthService } from '../../../../core/services/auth/auth.service';
import { Request } from '../../../../types/domain/request/request';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { Tooltip } from 'primeng/tooltip';
import { LabelSearchComponent } from '../label/label-search/label-search.component';
import { TaskService } from '../../../../api/services/task/task.service';
import { ActiveSpaceStore } from '../../../../core/stores/space/active-space.store';
import { RequestService } from '../../../../api/services/request/request.service';
import { LabelService } from '../../../../api/services/label/label.service';
import { TaskFetchOptionalField } from '../../../../api/services/task/query/task-fetch-optional-field';
import { LabelListQuery } from '../../../../api/services/label/query/label-list-query';
import { RequestStatus } from '../../../../types/domain/request/request-status';
import { RequestType } from '../../../../types/domain/request/request-type';
import { mergeDefined } from '../../../../util/type-utils';
import { Textarea } from 'primeng/textarea';
import { TaskStatus } from '../../../../types/domain/task/task-status';
import { CheckboxChangeEvent } from 'primeng/checkbox';
import { ToggleSwitch } from 'primeng/toggleswitch';
import { BannerComponent } from '../../util/banner/banner.component';
import { ErrorType } from '../../../../types/error-type';

@Component({
  selector: 'app-task',
  imports: [
    Fieldset,
    UserCardComponent,
    LabelComponent,
    RelativeTimePipe,
    Button,
    FormsModule,
    InputText,
    AutoFocus,
    Popover,
    RequestComponent,
    Tooltip,
    LabelSearchComponent,
    Textarea,
    ReactiveFormsModule,
    ToggleSwitch,
    BannerComponent,
  ],
  templateUrl: './task.component.html',
  styleUrl: './task.component.css',
})
export class TaskComponent implements OnInit {
  protected readonly TaskStatus = TaskStatus;
  protected readonly MaterialSymbol = MaterialSymbol;
  protected readonly task = signal<Task | undefined>(undefined);
  protected readonly taskRequests = signal<Request[]>([]);
  // labels assignment
  protected readonly userCanAddLabelsToTask = computed(
    () => this.task()?.capabilities?.canAddLabels.value,
  );
  protected readonly userCanRemoveLabelsFromTask = computed(
    () => this.task()?.capabilities?.canRemoveLabels.value,
  );
  protected readonly labels = signal<Label[]>([]);
  // title update
  protected readonly userCanChangeTaskTitle = computed(
    () => this.task()?.capabilities?.canChangeTitle.value,
  );
  protected readonly taskTitleMaxLength = TaskService.titleMaxLength;
  protected isChangingTaskTitle = false;
  protected updatedTaskTitle = '';
  // statement update
  protected userCanChangeTaskStatement = computed(
    () => this.task()?.capabilities?.canChangeStatement.value,
  );
  protected isChangingTaskStatement = false;
  protected updatedTaskStatement: string | undefined;
  // drafted status update
  protected userCanDraftTask = computed(() => this.task()?.capabilities?.canDraft.value);
  protected userCanUnDraftTask = computed(() => this.task()?.capabilities?.canUnDraft.value);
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
  private readonly taskService = inject(TaskService);
  private readonly labelService = inject(LabelService);
  private readonly requestService = inject(RequestService);
  private readonly activeSpaceStore = inject(ActiveSpaceStore);
  private readonly route = inject(ActivatedRoute);
  private readonly authService = inject(AuthService);
  private readonly space = this.activeSpaceStore.space;
  private readonly labelsPopover = viewChild.required<Popover>('labelsPopover');
  private labelsInitialized = false;
  private readonly labelsCursor = signal<string | undefined>(undefined);
  private readonly labelTextSearchFilter = signal<string | undefined>(undefined);
  private readonly labelIdNotInFilter = signal<Set<string>>(new Set<string>());
  private readonly labelListQuery = computed<LabelListQuery>(() => ({
    nameContains: this.labelTextSearchFilter(),
    spaceId: this.space()?.id,
    idNotIn: [...this.labelIdNotInFilter()],
    limit: 20,
    cursor: this.labelsCursor(),
  }));

  constructor() {
    effect(() => {
      this.labelIdNotInFilter.set(new Set<string>(this.task()?.labels?.items.map(l => l.id) ?? []));
    });
    effect(() => {
      this.loadPendingTaskAssignmentRequests();
    });
  }

  ngOnInit(): void {
    this.loadTask();
  }

  applyLabelsSearchQuery(searchQuery: string) {
    this.labelTextSearchFilter.set(searchQuery);
    this.loadPopupLabels();
  }

  protected reload(): void {
    this.loadTask();
    this.loadPendingTaskAssignmentRequests();
  }

  protected startEditingTitle(): void {
    this.isChangingTaskTitle = true;
  }

  protected loadPopupLabels(): void {
    this.labelService.listLabels(this.labelListQuery()).subscribe(labelsPage => {
      this.labels.set(labelsPage.items ?? []);
      this.labelsCursor.set(labelsPage.nextCursor);
      this.labelsInitialized = true;
    });
  }

  protected showAssignableLabels(event: Event): void {
    if (!this.labelsInitialized) {
      this.loadPopupLabels();
    }
    this.labelsPopover().show(event);
  }

  protected addLabelToTask(label: Label): void {
    const taskId = this.task()?.id;
    if (taskId !== undefined) {
      this.labels.update(currLabels => {
        const currLabelsSet = new Set<Label>(currLabels);
        currLabelsSet.delete(label);
        return [...currLabelsSet];
      });
      this.labelIdNotInFilter.update(currIds => currIds.add(label.id));
      this.taskService.addLabelToTask(taskId, label.id).subscribe(() => {
        this.task.update(task => {
          task!.labels!.items = [...task!.labels!.items, label];
          return task;
        });
      });
    }
  }

  protected removeLabelFromTask(label: Label): void {
    const taskId = this.task()?.id;
    if (taskId !== undefined) {
      this.labels.update(currLabels => structuredClone([...new Set<Label>(currLabels).add(label)]));
      this.labelIdNotInFilter.update(currIds => {
        currIds.delete(label.id);
        return currIds;
      });
      this.taskService.removeLabelFromTask(taskId, label.id).subscribe(() => {
        this.task.update(task => {
          task!.labels!.items = task!.labels!.items.filter(l => l.id !== label.id);
          return task;
        });
      });
    }
  }

  protected updateTitle(): void {
    this.isChangingTaskTitle = false;
    const taskId = this.task()?.id;
    if (taskId !== undefined) {
      if (this.updatedTaskTitle !== this.task()?.title) {
        this.taskService.updateTask(taskId, { title: this.updatedTaskTitle }).subscribe(task => {
          this.task.update(currTask => mergeDefined(currTask, task));
        });
      }
    }
  }

  protected startChangingTaskStatement(): void {
    this.isChangingTaskStatement = true;
  }

  protected stopChangingTaskStatement(): void {
    this.isChangingTaskStatement = false;
    this.updatedTaskStatement = this.task()?.statement;
  }

  protected updateStatement(): void {
    const task = this.task();
    this.isChangingTaskStatement = false;
    if (task !== undefined && task.statement !== this.updatedTaskStatement) {
      this.taskService
        .updateTask(task.id, {
          statement: this.updatedTaskStatement,
        })
        .subscribe(updatedTask => {
          this.task.update(currTask => mergeDefined(currTask, updatedTask));
        });
    }
  }

  protected updateDraftedStatus(event: CheckboxChangeEvent) {
    const task = this.task();
    if (task !== undefined) {
      this.taskService
        .updateTask(
          task.id,
          { status: event.checked ? TaskStatus.Drafted : TaskStatus.Unassigned },
          { fieldsToInclude: [TaskFetchOptionalField.Capabilities] },
        )
        .subscribe(updatedTask => {
          this.task.update(currTask => mergeDefined(currTask, updatedTask));
          this.activeSpaceStore.refetchFields(['tasks_statistics']);
        });
    }
  }

  private loadTask(): void {
    const taskId = this.route.snapshot.paramMap.get('id');
    if (!taskId) throw new Error('Missing route param: task id');
    this.taskService
      .getTask({
        id: taskId,
        fetchOptions: {
          fieldsToInclude: [
            TaskFetchOptionalField.Creator,
            TaskFetchOptionalField.Labels,
            TaskFetchOptionalField.Capabilities,
          ],
        },
      })
      .subscribe(task => {
        this.task.set(task);
        this.updatedTaskTitle = task.title;
        this.updatedTaskStatement = task.statement;
      });
  }

  private loadPendingTaskAssignmentRequests() {
    const userId = this.authService.user()?.id;
    if (userId !== undefined && userId == this.space()?.organizer!.id) {
      const taskId = this.task()?.id;
      if (taskId !== undefined) {
        this.requestService
          .listRequests({
            targetTaskId: taskId,
            status: RequestStatus.Pending,
            typeIn: [RequestType.TaskAssignment],
          })
          .subscribe(requestsPage => {
            this.taskRequests.set(requestsPage.items);
          });
      }
    }
  }
}
