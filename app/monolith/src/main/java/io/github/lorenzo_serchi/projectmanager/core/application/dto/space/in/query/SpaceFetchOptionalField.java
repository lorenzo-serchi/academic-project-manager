/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query;

import jakarta.annotation.Nonnull;

public enum SpaceFetchOptionalField {
  MEMBERSHIP(Category.OTHER),
  ORGANIZER(Category.OTHER),
  PREFERENCES(Category.OTHER),
  MEMBERSHIP_CAPABILITIES(Category.CAPABILITY),
  UPDATE_CAPABILITIES(Category.CAPABILITY),
  LABEL_CAPABILITIES(Category.CAPABILITY),
  TASK_CAPABILITIES(Category.CAPABILITY),
  TEAM_CAPABILITIES(Category.CAPABILITY),
  ANNOUNCEMENT_CAPABILITIES(Category.CAPABILITY),
  FAQ_CAPABILITIES(Category.CAPABILITY),
  ANNOUNCEMENT_STATS(Category.OTHER),
  LABEL_STATS(Category.OTHER),
  MEMBER_STATS(Category.OTHER),
  FAQ_STATS(Category.OTHER),
  TASK_STATS(Category.OTHER),
  TEAM_STATS(Category.OTHER),
  ASSIGNMENT_STATS(Category.OTHER);

  private final Category category;

  SpaceFetchOptionalField(@Nonnull Category category) {
    this.category = category;
  }

  public boolean isCapability() {
    return category == Category.CAPABILITY;
  }

  private enum Category {
    CAPABILITY,
    OTHER
  }
}
