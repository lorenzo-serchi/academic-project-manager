/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.PageMapper;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto.Builder;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.UserEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;

@ApplicationScoped
public class UserMapper {

  private final UserRoleMapper userRoleMapper;
  private final PageMapper pageMapper;

  @Inject
  UserMapper(@Nonnull UserRoleMapper userRoleMapper, @Nonnull PageMapper pageMapper) {
    this.userRoleMapper = userRoleMapper;
    this.pageMapper = pageMapper;
  }

  /** Map the provided {@code user} to a {@code UserDto} with non-optional fields set. */
  public @Nonnull UserDto toSummaryAppDto(@Nonnull User user) {
    return toAppDtoBuilder(user).build();
  }

  /**
   * Map the provided {@code user} to a {@code UserDto} with fields set based on {@code
   * fieldsToInclude}.
   *
   * <p><strong>Performance note</strong>: {@code user} is expected to be loaded with its {@code
   * roles} if {@link UserFetchOptionalField#ROLES ROLES} is in {@code fieldsToInclude}.
   *
   * @throws NullPointerException if {@code domainCapabilities} is {@code null} and {@link
   *     UserFetchOptionalField#CAPABILITIES CAPABILITIES } is in {@code fieldsToInclude}.
   */
  public @Nonnull UserDto toAppDto(
      @Nonnull User user,
      @Nullable UserCapabilities<DomainCapability> domainCapabilities,
      @Nonnull Set<UserFetchOptionalField> fieldsToInclude) {
    final var userDto = toAppDtoBuilder(user);
    for (UserFetchOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case ROLES -> userDto.roles(userRoleMapper.toDto(user.getRoles()));
            case EMAIL -> userDto.email(user.getEmail());
            case EMAIL_VERIFIED -> userDto.emailVerified(user.isEmailVerified());
            case CONTACT_EMAIL ->
                userDto.contactEmail(
                    user.getContactEmail() != null
                        ? user.getContactEmail().getEmailAddress()
                        : null);
            case CONTACT_PHONE ->
                userDto.contactPhoneNumber(
                    user.getContactPhone() != null
                        ? user.getContactPhone().getPhoneNumber()
                        : null);
            case ABOUT -> userDto.about(user.getAbout() != null ? user.getAbout().getText() : null);
            case SUMMARY ->
                userDto.summary(user.getSummary() != null ? user.getSummary().getText() : null);
            case PROFILE_PICTURE_URL ->
                userDto.profilePictureUrl(
                    user.getProfilePicture() != null ? user.getProfilePicture().getUrl() : null);
            case CAPABILITIES ->
                userDto.domainCapabilities(Objects.requireNonNull(domainCapabilities));
          };
    }
    return userDto.build();
  }

  public @Nonnull UserDto toSummaryAppDto(@Nonnull UserEntityDto entityDto) {
    return doToAppDto(entityDto, emptySet());
  }

  public @Nonnull CursoredPageDto<UserDto> toAppPageDto(
      @Nonnull CursoredPage<UserEntityDto> entityDtos,
      @Nonnull Set<UserListOptionalField> fieldsToInclude) {
    return pageMapper.toAppDto(entityDtos, entityDto -> doToAppDto(entityDto, fieldsToInclude));
  }

  private @Nonnull UserDto doToAppDto(
      @Nonnull UserEntityDto entityDto, @Nonnull Set<UserListOptionalField> fieldsToInclude) {
    // non-optional fields
    final var userDto =
        UserDto.newBuilder()
            .id(entityDto.userId().toString())
            .firstName(entityDto.firstName())
            .lastName(entityDto.lastName())
            .username(entityDto.username())
            .createdAt(entityDto.createdAt());
    for (UserListOptionalField fieldToInclude : fieldsToInclude) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToInclude) {
            case ROLES ->
                userDto.roles(userRoleMapper.toDto(Objects.requireNonNull(entityDto.roles())));
            case EMAIL -> userDto.email(entityDto.email());
            case EMAIL_VERIFIED ->
                userDto.emailVerified(Objects.requireNonNull(entityDto.emailVerified()));
            case CONTACT_EMAIL ->
                userDto.contactPhoneNumber(
                    Objects.requireNonNull(entityDto.contactEmail()).getEmailAddress());
            case CONTACT_PHONE ->
                userDto.contactPhoneNumber(
                    Objects.requireNonNull(entityDto.contactPhone()).getPhoneNumber());
            case ABOUT -> userDto.about(Objects.requireNonNull(entityDto.about()).getText());
            case SUMMARY -> userDto.summary(Objects.requireNonNull(entityDto.summary()).getText());
            case PROFILE_PICTURE_URL ->
                userDto.profilePictureUrl(
                    Objects.requireNonNull(entityDto.profilePicture()).getUrl());
          };
    }
    return userDto.build();
  }

  /** Map the provided {@code user} to a {@code UserDto.Builder} with non-optional fields set. */
  private @Nonnull Builder toAppDtoBuilder(@Nonnull User user) {
    return UserDto.newBuilder()
        .id(user.getUserId().toString())
        .firstName(user.getFirstName())
        .lastName(user.getLastName())
        .username(user.getUsername())
        .createdAt(user.getCreatedAt());
  }
}
