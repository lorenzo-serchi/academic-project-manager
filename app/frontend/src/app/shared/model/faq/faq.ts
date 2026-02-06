/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface Faq {
  id: string;
  question: string;
  answer: string;
  drafted: boolean;
  createdAt: string;
  modifiedAt: string;
  spaceId: string;
}
