/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { Space } from './space';
import { Page } from '../../page';
import { SpacesCapabilities } from './spaces-capabilities';

export interface Spaces {
  page: Page<Space>;
  capabilities: SpacesCapabilities;
}
