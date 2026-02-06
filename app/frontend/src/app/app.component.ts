/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, inject, signal } from '@angular/core';
import { NavigationError, Router, RouterOutlet } from '@angular/router';
import { ApiConfiguration } from './core/api/generated/api-configuration';
import { filter, map } from 'rxjs';
import { toSignal } from '@angular/core/rxjs-interop';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { LoadingView } from './shared/components/loading/loading.view';
import { Toast } from 'primeng/toast';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, ProgressSpinnerModule, LoadingView, Toast],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
})
export class AppComponent {
  title = 'frontend';
  private readonly router = inject(Router);
  isNavigating = computed(() => !!this.router.currentNavigation());
  private readonly apiConfig = inject(ApiConfiguration);
  private readonly lastFailedUrl = signal('');
  private readonly navigationErrors = toSignal(
    this.router.events.pipe(
      filter((event): event is NavigationError => event instanceof NavigationError),
      map(event => {
        this.lastFailedUrl.set(event.url);
        if (event.error) {
          console.error('Navigation error', event.error);
        }
        return 'Navigation failed. Please try again.';
      }),
    ),
    { initialValue: '' },
  );
  errorMessage = this.navigationErrors;

  constructor() {
    this.apiConfig.rootUrl = 'http://localhost:8081';
  }

  retryNavigation() {
    if (this.lastFailedUrl()) {
      this.router.navigateByUrl(this.lastFailedUrl());
    }
  }
}
