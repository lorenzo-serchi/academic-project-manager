/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.application.mappers.AbstractMapperImpl;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserCursor;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserDto;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.user.Email;
import org.codeberg.lorenzosm.core.domain.model.user.Picture;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserSummary;

@Dependent
public class UserMapper extends AbstractMapperImpl<UserEntityDto, UserSummaryDto> {

  private final UserRoleMapper userRoleMapper;

  @Inject
  UserMapper(
      @Nonnull CursorMapper<User, UserCursor> cursorMapper,
      @Nonnull UserRoleMapper userRoleMapper) {
    super(cursorMapper);
    this.userRoleMapper = userRoleMapper;
  }

  public @Nonnull UserDto toAppDto(@Nonnull User user) {
    return UserDto.newBuilder()
        .id(user.getUserId().asString())
        .firstName(user.getFirstName())
        .lastName(user.getLastName())
        .contactPhoneNumber(
            user.getContactPhone() != null ? user.getContactPhone().getPhoneNumber() : null)
        .email(user.getEmail())
        .username(user.getUsername())
        .summary(user.getSummary() != null ? user.getSummary().getText() : null)
        .emailVerified(user.isEmailVerified())
        .roles(userRoleMapper.toDto(user.getRoles()))
        // FIXME: [performance] N+1 is hidden here (about is lazy loaded)
        .about(user.getAbout() != null ? user.getAbout().getText() : null)
        .profilePictureUrl(
            user.getProfilePicture() != null ? user.getProfilePicture().getUrl() : null)
        .contactEmail(
            user.getContactEmail() != null ? user.getContactEmail().getEmailAddress() : null)
        .contactPhoneNumber(
            user.getContactPhone() != null ? user.getContactPhone().getPhoneNumber() : null)
        .build();
  }

  public @Nonnull UserSummaryDto toSummaryAppDto(@Nonnull User user) {
    return UserSummaryDto.newBuilder()
        .id(user.getUserId().asString())
        .firstName(user.getFirstName())
        .lastName(user.getLastName())
        .username(user.getUsername())
        .summary(user.getSummary() != null ? user.getSummary().getText() : null)
        .profilePictureUrl(
            user.getProfilePicture() != null ? user.getProfilePicture().getUrl() : null)
        .contactEmail(
            user.getContactEmail() != null ? user.getContactEmail().getEmailAddress() : null)
        .build();
  }

  @Override
  public @Nonnull UserSummaryDto toListableAppDto(@Nonnull UserEntityDto entityDto) {
    final var appDto =
        UserSummaryDto.newBuilder()
            .id(entityDto.userId().asString())
            .firstName(entityDto.firstName())
            .lastName(entityDto.lastName())
            .username(entityDto.username());
    if (entityDto.summary() != null) {
      final UserSummary summary = entityDto.summary();
      appDto.summary(summary.getText());
    }
    if (entityDto.profilePicture() != null) {
      final Picture profilePicture = entityDto.profilePicture();
      appDto.profilePictureUrl(profilePicture.getUrl());
    }
    if (entityDto.contactEmail() != null) {
      final Email contactEmail = entityDto.contactEmail();
      appDto.contactEmail(contactEmail.getEmailAddress());
    }
    return appDto.build();
  }
}
