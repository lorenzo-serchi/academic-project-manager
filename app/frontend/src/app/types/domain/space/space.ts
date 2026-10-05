/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { User } from '../user/user';
import { SpaceCapabilities } from './space-capabilities';
import { SpaceMember } from '../space-member/space-member';
import { SpaceStatistics } from '../space-statistics/space-statistics';
import { SpacePreferences } from './space-preferences';

export interface Space {
  id: string;
  name: string;
  description: string;
  discoverable: boolean;
  locked: boolean;
  createdAt: Date;
  membership?: SpaceMember | null;
  organizer?: User;
  statistics?: SpaceStatistics;
  preferences?: SpacePreferences;
  capabilities?: SpaceCapabilities;
}
