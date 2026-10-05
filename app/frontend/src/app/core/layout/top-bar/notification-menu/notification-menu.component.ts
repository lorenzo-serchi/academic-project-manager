import { Component, effect, inject, input, output, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { tap } from 'rxjs';
import { SortDirection } from '../../../../types/sort-direction';
import { AuthService } from '../../../../core/services/auth/auth.service';
import { MaterialSymbol } from '../../../../types/material-symbol';
import { InfiniteScrollDirective } from 'ngx-infinite-scroll';
import { NotificationComponent } from '../../../../shared/components/domain/notification/notification.component';
import { InboxService } from '../../../../api/services/inbox/inbox.service';
import { InboxEntryListQuery } from '../../../../api/services/inbox/query/inbox-entry-list-query';
import { InboxEntry } from '../../../../types/domain/inbox-entry/inbox-entry';
import { InboxEntrySortField } from '../../../../api/services/inbox/query/inbox-entry-sort-rule';

@Component({
  selector: 'app-notification-menu',
  imports: [RouterLink, InfiniteScrollDirective, NotificationComponent],
  templateUrl: './notification-menu.component.html',
  styleUrl: './notification-menu.component.css',
})
export class NotificationMenuComponent {
  public readonly visible = input<boolean>();
  public readonly navigate = output<void>();
  protected readonly updates = signal<InboxEntry[]>([]);
  protected readonly MaterialSymbol = MaterialSymbol;
  private readonly inboxService = inject(InboxService);
  private readonly authService = inject(AuthService);
  protected readonly user = this.authService.user;
  private readonly _unseenUpdatesCount = signal(0);
  public readonly unseenUpdatesCount = this._unseenUpdatesCount.asReadonly();
  private readonly updatesQuery: InboxEntryListQuery;
  private updatesInitialized = false;

  constructor() {
    this.updatesQuery = {
      seen: false,
      limit: 10,
      sortRules: [
        {
          sortField: InboxEntrySortField.CreatedAt,
          sortDirection: SortDirection.Desc,
        },
      ],
    };
    effect(() => {
      if (this.authService.authenticated()) {
        // FIXME [performance] inbox info could be fetched alongside user info
        // FIXME [bug] this runs twice at start...
        this.inboxService
          .getInbox()
          .pipe(
            tap(inbox => {
              this._unseenUpdatesCount.set(inbox.unseenUpdatesCount);
            }),
          )
          .subscribe();
      } else {
        this.updates.set([]);
        this._unseenUpdatesCount.set(0);
      }
    });
    effect(() => {
      if (this.authService.authenticated() && this.visible() && !this.updatesInitialized) {
        this.loadUpdates();
        this.updatesInitialized = true;
      }
    });
  }

  public onNavigate(): void {
    this.navigate.emit();
  }

  loadMoreUpdates() {
    if (this.updatesQuery.cursor) {
      this.inboxService.listInboxEntries(this.updatesQuery).subscribe(updatesPage => {
        this.updates.update(updates => {
          updates.push(...(updatesPage.items ?? []));
          return updates;
        });
        this.updatesQuery.cursor = updatesPage.nextCursor;
      });
    }
  }

  markUpdateAsSeen(update: InboxEntry) {
    this.inboxService.markInboxEntryAsSeen(update.id).subscribe(() => {
      this._unseenUpdatesCount.update(count => count - 1);
    });
    this.updates.update(updates => {
      return updates.filter(u => u.id !== update.id);
    });
  }

  onViewed(update: InboxEntry) {
    this.markUpdateAsSeen(update);
    this.navigate.emit();
  }

  private loadUpdates() {
    this.updatesQuery.cursor = undefined;
    return this.inboxService.listInboxEntries(this.updatesQuery).subscribe(updatesPage => {
      this.updates.set(updatesPage.items ?? []);
      this.updatesQuery.cursor = updatesPage.nextCursor;
    });
  }
}
