/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, input } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { TopBarComponent } from './top-bar/top-bar.component';
import { Inbox } from '../../types/domain/inbox/inbox';
import { DrawerComponent } from './drawer/drawer.component';

@Component({
  selector: 'app-layout',
  imports: [RouterOutlet, DrawerComponent, TopBarComponent],
  templateUrl: './layout.view.html',
  styleUrl: './layout.view.css',
})
export class LayoutView {
  readonly inbox = input<Inbox | undefined>(undefined);
}
