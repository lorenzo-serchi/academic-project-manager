/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AutoCompleteCompleteEvent, AutoCompleteModule } from 'primeng/autocomplete';
import { AutoFocusModule } from 'primeng/autofocus';

@Component({
  selector: 'app-space-search',
  imports: [AutoFocusModule, FormsModule, AutoCompleteModule],
  templateUrl: './space-search.component.html',
  styleUrl: './space-search.component.css',
})
export class SpaceSearchComponent {
  value?: string;
  items: string[] = ['test'];

  search(event: AutoCompleteCompleteEvent) {
    this.items = [...new Array(10).keys()].map(item => event.query + '-' + item);
  }
}
