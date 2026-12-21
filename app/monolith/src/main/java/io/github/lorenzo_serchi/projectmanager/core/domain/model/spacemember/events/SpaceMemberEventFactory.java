/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

public final class SpaceMemberEventFactory extends DomainEventFactory {

  private SpaceMemberEventFactory() {
    // This utility class should not be instantiated
  }

  /**
   * <strong>Performance note</strong>: {@code spaceMember} is expected to be loaded with its {@code
   * space}.
   */
  public static @Nonnull SpaceMemberCreated spaceMemberCreated(
      @Nonnull SpaceMember spaceMember, @Nonnull Instant timestamp) {
    return new SpaceMemberCreated(
        randomId(),
        timestamp,
        spaceMember.getSpaceMemberId(),
        spaceMember.getSpace().getSpaceId(),
        spaceMember.getSpace().getName(),
        spaceMember.getRole(),
        spaceMember.getUserId());
  }
}
