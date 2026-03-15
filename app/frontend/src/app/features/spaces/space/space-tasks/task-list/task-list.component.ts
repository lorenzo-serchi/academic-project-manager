/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, input, output, signal } from '@angular/core';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { TableModule } from 'primeng/table';
import { LabelComponent } from '../../../../../shared/components/label/label.component';
import { RouterLink } from '@angular/router';
import { TaskSummary } from '../../../../../shared/model/task/task-summary';
import { Card } from 'primeng/card';
import { DompurifyPipe } from '../../../../../core/pipes/dompurify.pipe';
import { LabelSummary } from '../../../../../shared/model/label/label-summary';

@Component({
  selector: 'app-task-list',
  imports: [InfiniteScrollDirective, TableModule, LabelComponent, RouterLink, Card, DompurifyPipe],
  templateUrl: './task-list.component.html',
  styleUrl: './task-list.component.css',
})
export class TaskListComponent {
  tasks = input.required<TaskSummary[]>();
  selectedTask = signal<TaskSummary | undefined>(undefined);
  taskSelected = output<TaskSummary>();
  labelFilterAdded = output<LabelSummary>();
  loadMoreTasksRequested = output<void>();

  addLabelFilter(label: LabelSummary) {
    this.labelFilterAdded.emit(label);
  }

  onSelectionChange(task: TaskSummary) {
    this.selectedTask.set(task);
    this.taskSelected.emit(task);
  }

  loadMoreTasks() {
    this.loadMoreTasksRequested.emit();
  }
}
