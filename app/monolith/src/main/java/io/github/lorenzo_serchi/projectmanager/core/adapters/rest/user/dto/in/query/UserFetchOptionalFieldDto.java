/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.in.query;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "UserFetchOptionalField",
    description =
        """
        Optional fields to request the inclusion of when a single user is returned. Values (case-insensitive):
        • roles - Roles of the user.
        • email - Account email of the user.
        • email_verified - Verification status of the user's account email.
        • contact_email - Contact email of the user.
        • contact_phone - Contact phone of the user.
        • about - About section of the user.
        • summary - Summary field of the user.
        • profile_picture_url - Profile picture URL of the user.
        • capabilities - Capabilities the current user has on the user.""")
public enum UserFetchOptionalFieldDto {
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
