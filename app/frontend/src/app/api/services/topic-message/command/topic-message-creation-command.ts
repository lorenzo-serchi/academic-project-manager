/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface TopicMessageCreationCommand {
  parentMessageId?: string;
  topicId: string;
  text: string;
}
