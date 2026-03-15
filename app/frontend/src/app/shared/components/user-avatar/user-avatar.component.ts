/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, input } from '@angular/core';
import { Avatar } from 'primeng/avatar';

@Component({
  selector: 'app-user-avatar',
  imports: [Avatar],
  templateUrl: './user-avatar.component.html',
  styleUrl: './user-avatar.component.css',
})
export class UserAvatarComponent {
  public readonly avatarUrl = input.required<string | undefined>();
  public readonly avatarAlt = input.required<string>();
  public readonly userId = input.required<string | undefined>();
  public readonly userFirstName = input.required<string | undefined>();
  public readonly size = input<'normal' | 'large' | 'xlarge' | undefined>('large');

  getFirstLetter(): string {
    const userFirstName = this.userFirstName() ?? '';
    return userFirstName.length ? userFirstName[0] : '';
  }

  getAvatarColor(): string {
    const userId = this.userId() ?? '';
    if (!userId) return '#212E3A';
    let hash = 0;
    for (let i = 0; i < userId.length; i++) {
      const charCodePoint = userId.codePointAt(i);
      // multiply by 31 and add char
      hash = (hash << 5) - hash + (charCodePoint ?? 0);
    }
    const hue = Math.abs(hash) % 360;
    return `hsl(${hue}, 70%, 65%)`;
  }
}
