/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, input, output, signal } from '@angular/core';
import { HoverCardComponent } from '../../util/hover-card/hover-card.component';
import { Label } from '../../../../types/domain/label/label';
import { NgTemplateOutlet } from '@angular/common';
import { Tooltip } from 'primeng/tooltip';
import { textColorShouldBeDark } from '../../../../util/color-utils';

@Component({
  selector: 'app-label',
  imports: [HoverCardComponent, NgTemplateOutlet, Tooltip],
  templateUrl: './label.component.html',
  styleUrl: './label.component.css',
})
export class LabelComponent {
  public readonly label = input.required<Label>();
  public readonly type = input<'actionable' | 'clickable' | 'hoverable'>('actionable');
  public readonly size = input<'small' | 'medium' | 'large'>('medium');
  public readonly actionIcon = input<string | undefined>();
  public readonly actionLabel = input<string | undefined>();
  public readonly actionPerformed = output<void>();
  public readonly clicked = output<Event>();
  protected readonly focused = signal<boolean>(false);
  protected readonly fontSizeClass = computed(() => {
    if (this.size() === 'small') {
      return 'text-[0.875rem]';
    } else if (this.size() === 'medium') {
      return 'text-1';
    } else {
      return 'text-[1.125rem]';
    }
  });
  protected readonly textColor = computed(() => {
    if (textColorShouldBeDark(this.label().color)) {
      return '#FFFFFF';
    } else {
      return '#000000';
    }
  });

  protected onAction(): void {
    this.actionPerformed.emit();
  }

  protected onClick(event: Event): void {
    this.clicked.emit(event);
  }
}
