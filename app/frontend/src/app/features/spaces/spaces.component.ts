/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { MenuItem } from 'primeng/api';
import { RoleService } from '../../core/services/auth/roles/role.service';
import { MaterialSymbol } from '../../types/material-symbol';
import { TabsComponent } from '../../shared/components/util/tabs/tabs.component';

@Component({
  selector: 'app-spaces',
  imports: [RouterOutlet, TabsComponent],
  templateUrl: './spaces.component.html',
  styleUrl: './spaces.component.css',
})
export class SpacesComponent {
  protected readonly tabs: MenuItem[];
  private readonly roleService = inject(RoleService);

  constructor() {
    this.tabs = [
      ...(this.roleService.isProfessor() || this.roleService.isStudent()
        ? [
            {
              routerLink: 'home',
              icon: MaterialSymbol.Home,
              label: 'Your spaces',
            },
          ]
        : []),
      {
        routerLink: 'explore',
        icon: MaterialSymbol.Explore,
        label: 'Explore',
      },
    ];
  }
}
