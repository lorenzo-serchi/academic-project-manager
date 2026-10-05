/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */
import { ErrorType } from './error-type';

export interface Capability {
  value: boolean;
  denialReasons?: {
    type?: ErrorType;
    text?: string;
  }[];
}
