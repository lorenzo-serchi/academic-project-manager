/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AutoCompleteModule } from 'primeng/autocomplete';
import { AutoFocusModule } from 'primeng/autofocus';
import { InputText } from 'primeng/inputtext';

@Component({
  selector: 'app-space-search',
  imports: [AutoFocusModule, FormsModule, AutoCompleteModule, InputText],
  templateUrl: './space-search.component.html',
  styleUrl: './space-search.component.css',
})
export class SpaceSearchComponent {
  querySubmitted = output<string>();
  searchQuery: string | undefined;

  onSubmit() {
    this.querySubmitted.emit(this.searchQuery ?? '');
  }
}
