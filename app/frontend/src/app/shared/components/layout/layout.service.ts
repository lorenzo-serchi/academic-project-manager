/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Injectable, signal } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class LayoutService {
  private readonly _sidebarVisible = signal(false);
  readonly sidebarVisible = this._sidebarVisible.asReadonly();

  hideSidebar() {
    this._sidebarVisible.set(false);
  }

  toggleSidebar() {
    this._sidebarVisible.update(visible => !visible);
  }

  changeSidebarVisibility(newVisible: boolean) {
    this._sidebarVisible.set(newVisible);
  }
}
