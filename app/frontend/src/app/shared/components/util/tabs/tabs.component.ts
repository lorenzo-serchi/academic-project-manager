import { Component, computed, inject, input } from '@angular/core';
import { Tab, TabList, Tabs } from 'primeng/tabs';
import { MenuItem } from 'primeng/api';
import { ActivatedRoute, NavigationEnd, Router, RouterLink } from '@angular/router';
import { NgTemplateOutlet } from '@angular/common';
import { distinctUntilChanged, filter, map } from 'rxjs';
import { toSignal } from '@angular/core/rxjs-interop';
import { Badge } from 'primeng/badge';

@Component({
  selector: 'app-tabs',
  imports: [Tabs, TabList, Tab, RouterLink, NgTemplateOutlet, Badge],
  templateUrl: './tabs.component.html',
  styleUrl: './tabs.component.css',
})
export class TabsComponent {
  public readonly tabs = input<MenuItem[]>([]);
  protected readonly tabsWithId = computed<MenuItem[]>(() => {
    return this.tabs().map(tab => {
      return {
        id: tab.routerLink.split('/').at(0),
        ...tab,
      };
    });
  });
  private readonly router: Router = inject(Router);
  private readonly route: ActivatedRoute = inject(ActivatedRoute);
  protected activeTab = toSignal(
    this.router.events.pipe(
      filter((event): event is NavigationEnd => event instanceof NavigationEnd),
      map(() => this.route.firstChild?.snapshot.url.at(0)?.path),
      distinctUntilChanged(),
    ),
    {
      initialValue: this.route.firstChild?.snapshot?.url.at(0)?.path,
    },
  );
}
