/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, computed, input, output, signal } from '@angular/core';
import { Tag } from 'primeng/tag';
import { HoverCardComponent } from '../hover-card/hover-card.component';
import { Fieldset } from 'primeng/fieldset';
import { LabelSummary } from '../../model/label/label-summary';
import { NgTemplateOutlet } from '@angular/common';
import { Chip } from 'primeng/chip';

@Component({
  selector: 'app-label',
  imports: [Tag, HoverCardComponent, Fieldset, NgTemplateOutlet, Chip],
  templateUrl: './label.component.html',
  styleUrl: './label.component.css',
})
export class LabelComponent {
  labelSummary = input.required<LabelSummary>();
  focused = signal<boolean>(false);
  removable = input<boolean>(false);
  removed = output<LabelSummary>();
  hoverable = input<boolean>(false);
  textColor = computed(() => {
    if (this.textColorShouldBeDark(this.labelSummary().color)) {
      return '#FFFFFF';
    } else {
      return '#000000';
    }
  });

  onRemove() {
    this.removed.emit(this.labelSummary());
  }

  // Source - https://stackoverflow.com/a
  // Posted by SudoPlz, modified by community. See post 'Timeline' for change history
  // Retrieved 2026-01-27, License - CC BY-SA 4.0
  private textColorShouldBeDark(bgColor: string): boolean {
    const color = bgColor.startsWith('#') ? bgColor.substring(1, 7) : bgColor;
    const r = Number.parseInt(color.substring(0, 2), 16); // hexToR
    const g = Number.parseInt(color.substring(2, 4), 16); // hexToG
    const b = Number.parseInt(color.substring(4, 6), 16); // hexToB
    const uiColors = [r / 255, g / 255, b / 255];
    const c = uiColors.map(col => {
      if (col <= 0.03928) {
        return col / 12.92;
      }
      return Math.pow((col + 0.055) / 1.055, 2.4);
    });
    const L = 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2];
    return L <= 0.179;
  }
}
