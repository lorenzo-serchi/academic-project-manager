/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.spacemember.events;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import org.codeberg.lorenzosm.common.domain.model.DomainEventFactory;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMemberId;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public final class SpaceMemberEventFactory extends DomainEventFactory {

  private SpaceMemberEventFactory() {}

  public static SpaceMemberCreated spaceMemberCreated(
      @Nonnull SpaceMemberId spaceMemberId,
      @Nonnull SpaceId spaceId,
      @Nonnull SpaceName spaceName,
      @Nonnull SpaceRole role,
      @Nonnull UserId userId) {
    return new SpaceMemberCreated(
        randomId(), Instant.now(), spaceMemberId, spaceId, spaceName, role, userId);
  }
}
