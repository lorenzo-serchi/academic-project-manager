/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { effect, Injectable, Signal, signal, WritableSignal } from '@angular/core';

export type Appearance = 'dark' | 'light';
export type AppearancePreference = 'dark' | 'light' | 'system';

@Injectable({
  providedIn: 'root',
})
export class ThemeService {
  public readonly appearancePreference: Signal<AppearancePreference>;
  private readonly appearancePreferenceKey = 'appearance';
  private readonly defaultAppearancePreference: AppearancePreference = 'system';
  private readonly appearance = signal<Appearance | undefined>(undefined);
  private readonly systemPrefersDarkMode: WritableSignal<boolean>;
  private readonly _appearancePreference: WritableSignal<AppearancePreference>;

  constructor() {
    const systemPrefersDarkModeQuery = globalThis.matchMedia('(prefers-color-scheme: dark)');
    const systemCurrentlyPrefersDarkMode = systemPrefersDarkModeQuery.matches;
    this.systemPrefersDarkMode = signal(systemCurrentlyPrefersDarkMode);
    systemPrefersDarkModeQuery.addEventListener('change', e =>
      this.systemPrefersDarkMode.set(e.matches),
    );

    const savedAppearancePreference =
      (localStorage.getItem(this.appearancePreferenceKey) as AppearancePreference | undefined) ??
      this.defaultAppearancePreference;
    this._appearancePreference = signal(savedAppearancePreference);
    this.appearancePreference = this._appearancePreference.asReadonly();

    effect(() => {
      this.updateAppearance(this.systemPrefersDarkMode(), this.appearancePreference());
    });
  }

  public setAppearancePreference(preference: AppearancePreference) {
    this._appearancePreference.set(preference);
  }

  private updateAppearance(
    systemPrefersDarkMode: boolean,
    appearancePreference?: AppearancePreference,
  ): void {
    if (
      appearancePreference === 'dark' ||
      (appearancePreference === 'system' && systemPrefersDarkMode)
    ) {
      document.querySelector('html')?.classList.add('dark');
      localStorage.setItem(this.appearancePreferenceKey, 'dark');
      this.appearance.set('dark');
    } else {
      document.querySelector('html')?.classList.remove('dark');
      localStorage.setItem(this.appearancePreferenceKey, 'light');
      this.appearance.set('light');
    }
  }
}
