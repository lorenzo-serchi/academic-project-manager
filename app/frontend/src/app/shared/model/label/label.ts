/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { LabelSummary } from './label-summary';

export interface Label {
  id: string;
  name: string;
  description?: string;
  color: string;
  parentLabel?: LabelSummary;
  childrenLabels: LabelSummary[];
  spaceId: string;
  createdAt: Date;
  modifiedAt: Date;
}
