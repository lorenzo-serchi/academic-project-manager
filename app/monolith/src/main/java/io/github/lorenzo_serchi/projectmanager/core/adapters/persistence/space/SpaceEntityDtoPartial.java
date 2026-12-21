/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.space;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user.UserEntityDtoPartial;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.SpaceEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpacePreferences;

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
