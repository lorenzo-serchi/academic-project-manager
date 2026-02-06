/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, inject } from '@angular/core';
import { MenuItem, PrimeIcons } from 'primeng/api';
import { ButtonModule } from 'primeng/button';
import { IconFieldModule } from 'primeng/iconfield';
import { InputIconModule } from 'primeng/inputicon';
import { SplitButtonModule } from 'primeng/splitbutton';
import { ToolbarModule } from 'primeng/toolbar';
import { LayoutService } from '../layout.service';
import { AuthService } from '../../../../core/services/auth/auth.service';
import { AvatarModule } from 'primeng/avatar';
import { MenuModule } from 'primeng/menu';
import { UserAvatarComponent } from '../../user-avatar/user-avatar.component';

@Component({
  selector: 'app-top-bar',
  imports: [
    ToolbarModule,
    ButtonModule,
    IconFieldModule,
    InputIconModule,
    SplitButtonModule,
    AvatarModule,
    MenuModule,
    UserAvatarComponent,
  ],
  templateUrl: './top-bar.component.html',
  styleUrl: './top-bar.component.css',
})
export class TopBarComponent {
  private readonly authService = inject(AuthService);
  private readonly layoutService = inject(LayoutService);
  readonly user = this.authService.user;
  readonly items: MenuItem[] = [
    {
      items: [
        {
          label: 'Account',
          icon: PrimeIcons.USER,
          command: () => {
            this.authService.goToAccountManagement();
          },
        },
        {
          label: 'Logout',
          icon: PrimeIcons.SIGN_OUT,
          routerLink: '',
          command: () => {
            this.authService.logout('');
          },
        },
      ],
    },
  ];

  login() {
    this.authService.login();
  }

  toggleSidebar() {
    this.layoutService.toggleSidebar();
  }
}
