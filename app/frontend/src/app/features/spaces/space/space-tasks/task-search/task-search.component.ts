/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { InputText } from 'primeng/inputtext';
import { IconField } from 'primeng/iconfield';
import { InputIcon } from 'primeng/inputicon';
import { AutoFocus } from 'primeng/autofocus';

@Component({
  selector: 'app-task-search',
  imports: [FormsModule, InputText, IconField, InputIcon, AutoFocus],
  templateUrl: './task-search.component.html',
  styleUrl: './task-search.component.css',
})
export class TaskSearchComponent {
  querySubmitted = output<string>();
  searchQuery: string | undefined;

  onSubmit() {
    this.querySubmitted.emit(this.searchQuery ?? '');
  }
}
