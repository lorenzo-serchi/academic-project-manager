/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

export interface SpaceStatistics {
  announcements?: number;
  labels?: number;
  members?: number;
  faqs?: SpaceFaqStatistics;
  tasks?: SpaceTaskStatistics;
  teams?: SpaceTeamStatistics;
  assignments?: SpaceAssignmentStatistics;
}

export interface SpaceFaqStatistics {
  total: number;
  notDrafted: number;
  drafted: number;
}

export interface SpaceTaskStatistics {
  total: number;
  drafted: number;
  available: number;
  requested: number;
  assigned: number;
}

export interface SpaceTeamStatistics {
  total: number;
  unverified: number;
  verified: number;
  active: number;
  retired: number;
}

export interface SpaceAssignmentStatistics {
  total: number;
  active: number;
  archived: number;
  published: number;
}
