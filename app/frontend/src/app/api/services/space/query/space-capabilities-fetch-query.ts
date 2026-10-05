/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { SpaceCapabilityCategory } from './space-capability-category';

export interface SpaceCapabilitiesFetchQuery {
  spaceId: string;
  capabilityCategoriesToFetch: SpaceCapabilityCategory[];
}
