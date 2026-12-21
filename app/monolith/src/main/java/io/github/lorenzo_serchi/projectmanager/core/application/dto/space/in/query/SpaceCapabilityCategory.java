/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query;

import jakarta.annotation.Nonnull;
import java.util.Optional;

public enum SpaceCapabilityCategory {
  MEMBERSHIP,
  UPDATE,
  LABEL,
  TASK,
  TEAM,
  ANNOUNCEMENT,
  FAQ;

  public static Optional<SpaceCapabilityCategory> fromFetchOptionalField(
      @Nonnull SpaceFetchOptionalField fetchOptionalField) {
    return Optional.ofNullable(
        switch (fetchOptionalField) {
          case MEMBERSHIP_CAPABILITIES -> SpaceCapabilityCategory.MEMBERSHIP;
          case UPDATE_CAPABILITIES -> SpaceCapabilityCategory.UPDATE;
          case LABEL_CAPABILITIES -> SpaceCapabilityCategory.LABEL;
          case TASK_CAPABILITIES -> SpaceCapabilityCategory.TASK;
          case TEAM_CAPABILITIES -> SpaceCapabilityCategory.TEAM;
          case ANNOUNCEMENT_CAPABILITIES -> SpaceCapabilityCategory.ANNOUNCEMENT;
          case FAQ_CAPABILITIES -> SpaceCapabilityCategory.FAQ;
          default -> null;
        });
  }
}
