/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, input } from '@angular/core';
import { hslToRgb, textColorShouldBeDark } from '../../../../util/color-utils';
import { NgClass } from '@angular/common';
import { User } from '../../../../types/domain/user/user';

export type AvatarSize = 'small' | 'medium' | 'large';

@Component({
  selector: 'app-user-avatar',
  imports: [NgClass],
  templateUrl: './user-avatar.component.html',
  styleUrl: './user-avatar.component.css',
})
export class UserAvatarComponent {
  public readonly user = input.required<User>();
  public readonly avatarAlt = input<string>();
  public readonly size = input<AvatarSize>('medium');
  protected readonly firstLetter = computed(() => {
    const userFirstName = this.user().firstName;
    return userFirstName.length > 0 ? userFirstName[0] : '';
  });
  protected readonly avatarColor = computed(() => {
    const userId = this.user().id;
    let hash = 0;
    for (let i = 0; i < userId.length; i++) {
      const charCodePoint = userId.codePointAt(i);
      // multiply by 31 and add char
      hash = (hash << 5) - hash + (charCodePoint ?? 0);
    }
    const hue = Math.abs(hash) % 100;
    return hslToRgb(hue / 100, 0.7, 0.65);
  });
  protected readonly textColor = computed(() => {
    if (textColorShouldBeDark(this.avatarColor())) {
      return '#FFFFFF';
    } else {
      return '#000000';
    }
  });
  protected readonly avatarSize = computed(() => {
    switch (this.size()) {
      case 'small':
        return 'avatar-small';
      case 'medium':
        return 'avatar-medium';
      case 'large':
        return 'avatar-large';
    }
  });
}
