/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, input } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Panel } from 'primeng/panel';
import { UserCardComponent } from '../../../../../shared/components/user-card/user-card.component';
import { Checkbox } from 'primeng/checkbox';
import { FormsModule } from '@angular/forms';
import { Tab, TabList, Tabs } from 'primeng/tabs';
import { Team } from '../../../../../shared/model/team/team';

@Component({
  selector: 'app-team-detail',
  imports: [DatePipe, Panel, UserCardComponent, Checkbox, FormsModule, Tab, TabList, Tabs],
  templateUrl: './team-detail.component.html',
  styleUrl: './team-detail.component.css',
})
export class TeamDetailComponent {
  team = input<Team | undefined>(undefined);
}
