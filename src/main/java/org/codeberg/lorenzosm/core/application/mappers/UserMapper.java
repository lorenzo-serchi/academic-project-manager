/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import org.codeberg.lorenzosm.common.application.mappers.AbstractMapperImpl;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserDto;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.user.Email;
import org.codeberg.lorenzosm.core.domain.model.user.Picture;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Dependent
public class UserMapper extends AbstractMapperImpl<UserEntityDto, UserSummaryDto> {

  private final UserRoleMapper userRoleMapper;

  @Inject
  UserMapper(@Nonnull CursorMapper cursorMapper, @Nonnull UserRoleMapper userRoleMapper) {
    super(cursorMapper);
    this.userRoleMapper = userRoleMapper;
  }

  // FIXME: [readability]
  public @Nonnull UserDto toAppDto(@Nonnull User user) {
    return UserDto.newBuilder()
        .id(user.getUserId().asString())
        .firstName(user.getFirstName())
        .lastName(user.getLastName())
        .contactPhoneNumber(
            user.getContactPhone() != null ? user.getContactPhone().getPhoneNumber() : null)
        .email(user.getEmail())
        .username(user.getUsername())
        .emailVerified(user.isEmailVerified())
        .roles(userRoleMapper.toDto(user.getRoles()))
        // FIXME: [performance] N+1 is hidden here (about is lazy loaded)
        .about(user.getAbout() != null ? user.getAbout().getText() : null)
        .profilePictureUrl(
            user.getProfilePicture() != null ? user.getProfilePicture().getUrl() : null)
        .contactEmail(
            user.getContactEmail() != null ? user.getContactEmail().getEmailAddress() : null)
        .contactPhoneNumber(user.getContactPhone().getPhoneNumber())
        .build();
  }

  public @Nonnull UserSummaryDto toSummaryAppDto(@Nonnull User user) {
    return UserSummaryDto.newBuilder()
        .id(user.getUserId().asString())
        .firstName(user.getFirstName())
        .lastName(user.getLastName())
        .username(user.getUsername())
        .profilePictureUrl(
            user.getProfilePicture() != null ? user.getProfilePicture().getUrl() : null)
        .contactEmail(
            user.getContactEmail() != null ? user.getContactEmail().getEmailAddress() : null)
        .build();
  }

  @Override
  public @Nonnull UserSummaryDto toSummaryAppDto(@Nonnull UserEntityDto entityDto) {
    final var appDto = UserSummaryDto.newBuilder();

    if (entityDto.userId() != null) {
      appDto.id(entityDto.userId().asString());
    }
    if (entityDto.firstName() != null) {
      appDto.firstName(entityDto.firstName());
    }
    if (entityDto.lastName() != null) {
      appDto.lastName(entityDto.lastName());
    }
    if (entityDto.userId() != null) {
      appDto.username(entityDto.username());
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
