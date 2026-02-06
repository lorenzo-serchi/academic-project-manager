/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

import { UserRole } from './user-role';

export interface User {
  id: string;
  firstName: string;
  lastName: string;
  fullName: string;
  username: string;
  profilePictureUrl?: string;
  email: string;
  emailVerified: boolean;
  contactEmail?: string;
  contactPhoneNumber?: string;
  roles: UserRole[];
  about?: string;
  createdAt: Date;
}
