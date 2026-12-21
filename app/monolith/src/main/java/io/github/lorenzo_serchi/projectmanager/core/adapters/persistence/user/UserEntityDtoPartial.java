/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.UserEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Email;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Phone;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Picture;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserAbout;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSummary;

public record UserEntityDtoPartial(
    // non-optional fields
    long id,
    @Nonnull UserIdExt userId,
    @Nonnull String firstName,
    @Nonnull String lastName,
    @Nonnull String username,
    @Nonnull Instant createdAt,
    // optional fields
    @Nullable String email,
    @Nullable Boolean emailVerified,
    @Nullable Email contactEmail,
    @Nullable Phone contactPhone,
    @Nullable UserAbout about,
    @Nullable UserSummary summary,
    @Nullable Picture profilePicture)
    implements EntityDto {

  /** Creates an {@code UserEntityDto} with non-optional fields set. */
  public @Nonnull UserEntityDto toSummaryDto() {
    return doToCompleteDtoBuilder().build();
  }

  /** Creates an {@code UserEntityDto.Builder} with non-optional fields set. */
  public @Nonnull UserEntityDto.Builder toCompleteDtoBuilder() {
    return doToCompleteDtoBuilder();
  }

  /** Creates an {@code UserEntityDto.Builder} with non-optional fields set */
  private @Nonnull UserEntityDto.Builder doToCompleteDtoBuilder() {
    return UserEntityDto.newBuilder()
        .id(id)
        .userId(userId)
        .firstName(firstName)
        .lastName(lastName)
        .username(username)
        .createdAt(createdAt);
  }
}
