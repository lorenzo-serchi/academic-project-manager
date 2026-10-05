/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.user.in.query;

public enum UserFetchOptionalField {
  ROLES,
  EMAIL,
  EMAIL_VERIFIED,
  CONTACT_EMAIL,
  CONTACT_PHONE,
  ABOUT,
  SUMMARY,
  PROFILE_PICTURE_URL,
  CAPABILITIES
}
