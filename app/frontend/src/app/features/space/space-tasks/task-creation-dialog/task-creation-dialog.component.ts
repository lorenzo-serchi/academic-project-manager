import { Component, computed, effect, inject, input, output, signal } from '@angular/core';
import {
  FormBuilder,
  FormControl,
  FormGroup,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { TaskService } from '../../../../api/services/task/task.service';
import { ActiveSpaceStore } from '../../../../core/stores/space/active-space.store';
import { ActivatedRoute, Router } from '@angular/router';
import { MessageService } from 'primeng/api';
import { DialogComponent } from '../../../../shared/components/util/dialog/dialog.component';
import { InputText } from 'primeng/inputtext';
import { Message } from 'primeng/message';
import { Textarea } from 'primeng/textarea';
import { Button } from 'primeng/button';
import { Tooltip } from 'primeng/tooltip';
import { ToggleSwitch } from 'primeng/toggleswitch';

interface TaskCreationForm {
  title: FormControl<string>;
  statement: FormControl<string | null>;
  drafted: FormControl<boolean | null>;
  labels: FormControl<string[]>;
}

@Component({
  selector: 'app-task-creation-dialog',
  imports: [
    DialogComponent,
    ReactiveFormsModule,
    InputText,
    Message,
    Textarea,
    Button,
    Tooltip,
    ToggleSwitch,
  ],
  templateUrl: './task-creation-dialog.component.html',
  styleUrl: './task-creation-dialog.component.css',
})
export class TaskCreationDialogComponent {
  // inputs & outputs
  public visible = input<boolean>(false);
  public visibleChange = output<boolean>();
  protected readonly taskCreationForm: FormGroup<TaskCreationForm>;
  protected readonly taskCreationFormSubmitted = signal(false);
  protected readonly taskTitleMaxLength = TaskService.titleMaxLength;
  protected readonly taskStatementMaxLength = TaskService.statementMaxLength;
  private readonly taskService = inject(TaskService);
  private readonly activeSpaceStore = inject(ActiveSpaceStore);
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly messageService = inject(MessageService);
  private readonly space = this.activeSpaceStore.space;
  // task creation
  protected readonly userCanCreateNonDraftedTask = computed(
    () => this.space()?.capabilities?.canCreateNonDraftedTask,
  );

  constructor() {
    this.taskCreationForm = this.fb.group({
      title: this.fb.control('', {
        nonNullable: true,
        validators: [Validators.required, Validators.maxLength(this.taskTitleMaxLength)],
      }),
      statement: ['', Validators.maxLength(this.taskStatementMaxLength)],
      drafted: this.fb.control<boolean>(true),
      labels: this.fb.control<string[]>([], { nonNullable: true }),
    });
    effect(() => {
      if (!this.userCanCreateNonDraftedTask()?.value) {
        this.taskCreationForm.controls.drafted.disable();
      } else {
        this.taskCreationForm.controls.drafted.enable();
      }
    });
  }

  resetTaskCreationForm() {
    this.taskCreationFormSubmitted.set(false);
    this.taskCreationForm.reset();
  }

  createTask() {
    const spaceId = this.space()?.id;
    if (spaceId !== undefined && this.taskCreationForm.valid) {
      this.taskService
        .createTask({
          spaceId: spaceId,
          title: this.taskCreationForm.controls.title.value,
          statement: this.taskCreationForm.controls.statement.value ?? undefined,
          drafted: this.taskCreationForm.controls.drafted.value ?? undefined,
          labelIds: this.taskCreationForm.controls.labels.value,
        })
        .subscribe(task => {
          this.resetTaskCreationForm();
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Task created',
          });
          this.router.navigate([task.id], { relativeTo: this.route });
        });
    }
  }
}
