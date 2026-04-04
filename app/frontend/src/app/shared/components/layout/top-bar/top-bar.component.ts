/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, effect, inject, signal, viewChild } from '@angular/core';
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
import { OverlayBadgeModule } from 'primeng/overlaybadge';
import { InboxService } from '../../../../core/services/updates/inbox.service';
import { Update } from '../../../model/inbox/update';
import { ListUpdatesQuery } from '../../../model/inbox/list-updates-query';
import { NotificationComponent } from '../../notification/notification.component';
import { ClassNames } from 'primeng/classnames';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { Popover } from 'primeng/popover';
import { SortDirection } from '../../../model/sort-direction';
import { UpdateSortField } from '../../../model/inbox/update-sort-rule';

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
    OverlayBadgeModule,
    NotificationComponent,
    ClassNames,
    InfiniteScrollDirective,
    Popover,
  ],
  templateUrl: './top-bar.component.html',
  styleUrl: './top-bar.component.css',
})
export class TopBarComponent {
  private readonly authService = inject(AuthService);
  private readonly layoutService = inject(LayoutService);
  private readonly inboxService = inject(InboxService);
  private readonly notificationsMenu = viewChild.required<Popover>('op');
  readonly user = this.authService.user;
  unseenUpdatesCount = signal<number>(0);
  updates = signal<Update[]>([]);
  listUpdatesQuery: ListUpdatesQuery = {
    seen: false,
    limit: 10,
    sort: [
      {
        sortField: UpdateSortField.CreatedAt,
        sortDirection: SortDirection.Desc,
      },
    ],
  };
  readonly accountMenuItems: MenuItem[] = [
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

  constructor() {
    effect(() => {
      if (this.authService.authenticated()) {
        this.inboxService.getInbox().subscribe(inbox => {
          this.unseenUpdatesCount.set(inbox.unseenUpdatesCount);
        });
        this._loadMoreUpdates();
      }
    });
  }

  loadMoreUpdates() {
    if (this.listUpdatesQuery.cursor) {
      this._loadMoreUpdates();
    }
  }

  private _loadMoreUpdates() {
    this.inboxService.listUpdates(this.listUpdatesQuery).subscribe(updatesPage => {
      this.updates.update(updates => {
        updates.push(...(updatesPage.data ?? []));
        return updates;
      });
      this.listUpdatesQuery.cursor = updatesPage.nextCursor;
    });
  }

  toggleNotificationsMenu(event: Event) {
    this.notificationsMenu().toggle(event);
  }

  login() {
    this.authService.login();
  }

  toggleSidebar() {
    this.layoutService.toggleSidebar();
  }

  markUpdateAsSeen(update: Update) {
    this.inboxService.markUpdateAsSeen(update.id).subscribe(() => {
      this.unseenUpdatesCount.update(count => --count);
    });
    this.updates.update(updates => {
      return updates.filter(u => u.id !== update.id);
    });
  }
}
