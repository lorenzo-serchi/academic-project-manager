/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Label } from '../label/label';
import { Page } from '../../page';
import { FaqCapabilities } from './faq-capabilities';

export interface Faq {
  id: string;
  spaceId: string;
  question: string;
  answer: string;
  drafted: boolean;
  createdAt: Date;
  modifiedAt: Date | null;
  labels?: Page<Label>;
  capabilities?: FaqCapabilities;
}
