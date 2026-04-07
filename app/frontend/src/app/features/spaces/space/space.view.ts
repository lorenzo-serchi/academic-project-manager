/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, input } from '@angular/core';
import { TabsModule } from 'primeng/tabs';
import { MenuItem, PrimeIcons } from 'primeng/api';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { Tooltip } from 'primeng/tooltip';
import { Space } from '../../../shared/model/space/space';

@Component({
  selector: 'app-space',
  imports: [TabsModule, RouterLink, RouterLinkActive, RouterOutlet, Tooltip],
  templateUrl: './space.view.html',
  styleUrl: './space.view.css',
})
export class SpaceView {
  readonly space = input.required<Space>();
  readonly tabs: MenuItem[] = [
    {
      routerLink: './home',
      icon: PrimeIcons.HOME,
      label: 'Home',
    },
    {
      routerLink: './tasks',
      icon: PrimeIcons.FILE,
      label: 'Tasks',
    },
    {
      routerLink: './assignments',
      icon: PrimeIcons.BRIEFCASE,
      label: 'Assignments',
    },
    {
      routerLink: './members',
      icon: PrimeIcons.USER,
      label: 'Members',
    },
    {
      routerLink: './teams',
      icon: PrimeIcons.USERS,
      label: 'Teams',
    },
    {
      routerLink: './labels',
      icon: PrimeIcons.TAG,
      label: 'Labels',
    },
    {
      routerLink: './faqs',
      icon: PrimeIcons.QUESTION_CIRCLE,
      label: 'FAQ',
    },
  ];
}
