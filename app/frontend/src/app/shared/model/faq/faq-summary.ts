/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { LabelSummary } from '../label/label-summary';

export interface FaqSummary {
  id: string;
  question: string;
  answerSummary: string;
  drafted?: boolean;
  modifiedAt: Date;
  labels: LabelSummary[];
}
