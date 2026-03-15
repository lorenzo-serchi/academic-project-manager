/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, input, signal } from '@angular/core';
import { UserAvatarComponent } from '../user-avatar/user-avatar.component';
import { ButtonDirective } from 'primeng/button';
import { RouterLink } from '@angular/router';
import { HoverCardComponent } from '../hover-card/hover-card.component';
import { UserSummary } from '../../model/user/user-summary';

@Component({
  selector: 'app-user-card',
  imports: [UserAvatarComponent, ButtonDirective, RouterLink, HoverCardComponent],
  templateUrl: './user-card.component.html',
  styleUrl: './user-card.component.css',
})
export class UserCardComponent {
  focused = signal<boolean>(false);
  public readonly avatarAlt = input.required<string>();
  public readonly user = input.required<UserSummary>();
  public readonly avatarTriggerSize = input<'normal' | 'large' | 'xlarge' | undefined>('large');
}
