/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Component, input } from '@angular/core';
import { Fieldset } from 'primeng/fieldset';
import { Panel } from 'primeng/panel';
import { LabelSummary } from '../../../../../shared/model/label/label-summary';

@Component({
  selector: 'app-label-detail',
  imports: [Fieldset, Panel],
  templateUrl: './label-detail.view.html',
  styleUrl: './label-detail.view.css',
})
export class LabelDetailView {
  label = input<LabelSummary | undefined>();
}
