/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.space;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.application.EntityDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.user.UserEntityDtoPartial;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.SpaceEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpacePreferences;

public record SpaceEntityDtoPartial(
    // non-optional fields
    long id,
    @Nonnull SpaceIdExt spaceId,
    @Nonnull SpaceName name,
    @Nonnull String descriptionSummary,
    @Nonnull Boolean locked,
    @Nonnull Boolean discoverable,
    @Nonnull Instant createdAt,
    // optional fields
    @Nullable UserEntityDtoPartial organizer,
    @Nullable SpacePreferences preferences)
    implements EntityDto {

  /** Creates a {@code SpaceEntityDto} with non-optional fields set. */
  public @Nonnull SpaceEntityDto toSummaryDto() {
    return doToCompleteDtoBuilder().build();
  }

  /** Creates a {@code SpaceEntityDto.Builder} with non-optional fields set. */
  public @Nonnull SpaceEntityDto.Builder toCompleteDtoBuilder() {
    return doToCompleteDtoBuilder();
  }

  private @Nonnull SpaceEntityDto.Builder doToCompleteDtoBuilder() {
    return SpaceEntityDto.newBuilder()
        .id(id)
        .spaceId(spaceId)
        .name(name)
        .descriptionSummary(descriptionSummary)
        .locked(locked)
        .discoverable(discoverable)
        .createdAt(createdAt);
  }
}
