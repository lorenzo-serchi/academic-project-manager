/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { computed, Injectable, Signal, signal, WritableSignal } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class LayoutService {
  public readonly largerThanPhone: Signal<boolean>;
  public readonly largerThanTablet: Signal<boolean>;
  public readonly largerThanLaptop: Signal<boolean>;
  public readonly largerThanDesktop: Signal<boolean>;
  public readonly largerThanWidescreen: Signal<boolean>;
  public readonly smallerThanPhone = computed(() => !this.largerThanPhone());
  public readonly smallerThanTablet = computed(() => !this.largerThanTablet());
  public readonly smallerThanLaptop = computed(() => !this.largerThanLaptop());
  public readonly smallerThanDesktop = computed(() => !this.largerThanDesktop());
  public readonly smallerThanWidescreen = computed(() => !this.largerThanWidescreen());
  private readonly _sidebarVisible = signal(false);
  public readonly sidebarVisible = this._sidebarVisible.asReadonly();
  // Tailwind breakpoints
  private readonly _sm: WritableSignal<boolean>;
  private readonly _md: WritableSignal<boolean>;
  private readonly _lg: WritableSignal<boolean>;
  private readonly _xl: WritableSignal<boolean>;
  private readonly _2xl: WritableSignal<boolean>;

  constructor() {
    const _smQuery = globalThis.matchMedia('(min-width: 640px)');
    const _mdQuery = globalThis.matchMedia('(min-width: 768px)');
    const _lgQuery = globalThis.matchMedia('(min-width: 1024px)');
    const _xlQuery = globalThis.matchMedia('(min-width: 1280px)');
    const _2xlQuery = globalThis.matchMedia('(min-width: 1536px)');

    this._sm = signal(_smQuery.matches);
    this._md = signal(_mdQuery.matches);
    this._lg = signal(_lgQuery.matches);
    this._xl = signal(_xlQuery.matches);
    this._2xl = signal(_2xlQuery.matches);

    this.largerThanPhone = this._sm.asReadonly();
    this.largerThanTablet = this._md.asReadonly();
    this.largerThanLaptop = this._lg.asReadonly();
    this.largerThanDesktop = this._xl.asReadonly();
    this.largerThanWidescreen = this._2xl.asReadonly();

    _smQuery.addEventListener('change', e => this._sm.set(e.matches));
    _mdQuery.addEventListener('change', e => this._md.set(e.matches));
    _lgQuery.addEventListener('change', e => this._lg.set(e.matches));
    _xlQuery.addEventListener('change', e => this._xl.set(e.matches));
    _2xlQuery.addEventListener('change', e => this._2xl.set(e.matches));
  }

  hideSidebar() {
    this._sidebarVisible.set(false);
  }

  toggleSidebar() {
    this._sidebarVisible.update(visible => !visible);
  }

  changeSidebarVisibility(newVisible: boolean) {
    this._sidebarVisible.set(newVisible);
  }
}
