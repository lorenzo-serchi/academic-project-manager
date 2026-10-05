/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, input, OnInit, signal } from '@angular/core';
import { UserAvatarComponent } from '../user-avatar/user-avatar.component';
import { ButtonDirective } from 'primeng/button';
import { RouterLink } from '@angular/router';
import { HoverCardComponent } from '../hover-card/hover-card.component';
import { NgTemplateOutlet } from '@angular/common';
import { User } from '../../../../types/domain/user/user';

@Component({
  selector: 'app-user-card',
  imports: [UserAvatarComponent, ButtonDirective, RouterLink, HoverCardComponent, NgTemplateOutlet],
  templateUrl: './user-card.component.html',
  styleUrl: './user-card.component.css',
})
export class UserCardComponent implements OnInit {
  focused = signal<boolean>(false);
  public readonly interactive = input(true);
  public readonly avatarAlt = input<string>();
  public readonly user = input.required<User>();
  public readonly includeAvatarInTrigger = input(true);
  public readonly triggerText = input<string | undefined>(undefined);
  _triggerText!: string;

  ngOnInit() {
    const providedTriggerText = this.triggerText();
    if (providedTriggerText === undefined) {
      this._triggerText = this.user().fullName;
    } else {
      this._triggerText = providedTriggerText;
    }
  }
}
