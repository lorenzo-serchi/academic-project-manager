/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UserRole } from './user-role';
import { UserCapabilities } from './user-capabilities';

export interface User {
  id: string;
  firstName: string;
  lastName: string;
  fullName: string;
  username: string;
  createdAt: Date;
  roles?: UserRole[];
  email?: string;
  emailVerified?: boolean;
  contactEmail?: string | null;
  contactPhoneNumber?: string | null;
  about?: string | null;
  summary?: string | null;
  profilePictureUrl?: string | null;
  capabilities?: UserCapabilities;
}
