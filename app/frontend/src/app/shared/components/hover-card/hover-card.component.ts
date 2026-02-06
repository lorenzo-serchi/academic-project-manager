/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import {
  Component,
  contentChild,
  effect,
  input,
  output,
  TemplateRef,
  viewChild,
} from '@angular/core';
import { Popover } from 'primeng/popover';
import { NgTemplateOutlet } from '@angular/common';
import { Subscription, timer } from 'rxjs';

@Component({
  selector: 'app-hover-card',
  imports: [Popover, NgTemplateOutlet],
  templateUrl: './hover-card.component.html',
  styleUrl: './hover-card.component.css',
})
export class HoverCardComponent {
  readonly triggerRef = contentChild.required('trigger', { read: TemplateRef });
  readonly cardRef = contentChild.required('card', { read: TemplateRef });
  readonly primeNgPopoverRef = viewChild.required(Popover);
  readonly loadCardTriggered = output();
  readonly focused = input<boolean>(false);
  readonly showDelay = input<number>(1000);
  readonly hideDelay = input<number>(300);
  readonly loadDelay = input<number>(this.showDelay() - 200);
  private showTimer?: Subscription;
  private hideTimer?: Subscription;
  private loadTimer?: Subscription;
  private visible = false;

  constructor() {
    effect(() => {
      if (this.focused()) {
        this.hideTimer?.unsubscribe();
      } else {
        this.onExit();
      }
    });
  }

  onEnter(event: MouseEvent): void {
    this.showTimer?.unsubscribe();
    this.hideTimer?.unsubscribe();
    if (this.visible) return;
    this.showTimer = timer(this.showDelay()).subscribe(() => {
      this.visible = true;
      this.primeNgPopoverRef().show(event);
    });
    this.loadTimer = timer(this.loadDelay()).subscribe(() => {
      this.loadCardTriggered.emit();
    });
  }

  onExit() {
    if (!this.focused()) {
      this.resetTimers();
      if (!this.visible) return;
      this.hideTimer = timer(this.hideDelay()).subscribe(() => {
        this.visible = false;
        this.primeNgPopoverRef().hide();
      });
    }
  }

  onShow() {
    this.resetTimers();
    this.visible = true;
  }

  onHide() {
    this.resetTimers();
    this.visible = false;
  }

  private resetTimers() {
    this.showTimer?.unsubscribe();
    this.loadTimer?.unsubscribe();
    this.hideTimer?.unsubscribe();
  }
}
