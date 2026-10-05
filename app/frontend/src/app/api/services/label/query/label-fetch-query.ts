/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { LabelFetchOptions } from './label-fetch-options';

export interface LabelFetchQuery {
  id: string;
  fetchOptions?: LabelFetchOptions;
}
