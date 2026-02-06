/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface LabelSummary {
  id: string;
  name: string;
  description: string;
  color: string;
  childrenCount: number;
  parentLabelId?: string;
  childrenLabels?: LabelSummary[];
}
