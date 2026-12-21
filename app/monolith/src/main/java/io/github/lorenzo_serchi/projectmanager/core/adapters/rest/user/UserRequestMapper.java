/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSpecification.userEmailVerificationStatusIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSpecification.userFirstNameIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSpecification.userFullNameContains;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSpecification.userIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSpecification.userIsCreatedAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSpecification.userIsCreatedBefore;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSpecification.userLastNameIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSpecification.userRoleIs;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.net.URI;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.PaginationRequestMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.SortRuleMapper;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.JsonPatchUtil;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.Builder;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.in.query.UserFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.in.query.UserFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.in.query.UserFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.in.query.UserListOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.in.query.UserListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.in.query.UserSortRuleDto.UserSortFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.command.UserUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserSortRule.UserSortField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.UserRoleMapper;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Email;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Phone;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Picture;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserAbout;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserRole;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSummary;

@Dependent
public class UserRequestMapper {

  private final JsonPatchUtil jsonPatchUtil;
  private final UserRoleMapper userRoleMapper;
  private final IdMapper idMapper;
  private final SortRuleMapper sortRuleMapper;
  private final PaginationRequestMapper paginationRequestMapper;

  @Inject
  UserRequestMapper(
      @Nonnull JsonPatchUtil jsonPatchUtil,
      @Nonnull UserRoleMapper userRoleMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull SortRuleMapper sortRuleMapper,
      @Nonnull PaginationRequestMapper paginationRequestMapper) {
    this.jsonPatchUtil = jsonPatchUtil;
    this.userRoleMapper = userRoleMapper;
    this.idMapper = idMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.paginationRequestMapper = paginationRequestMapper;
  }

  @Nonnull
  UserUpdateCommand toUpdateCommand(@Nonnull UserDto currentUser, @Nonnull JsonNode patch) {
    final var update = UserUpdateCommand.newBuilder(UserIdExt.of(currentUser.id()));
    jsonPatchUtil
        .applyMergePatch(UserDto.class, currentUser, patch)
        .forEachChangedField(
            (fieldName, patchedUser) -> {
              switch (fieldName) {
                case UserDto.CONTACT_EMAIL_KEY -> {
                  final String patchedContactEmail =
                      Objects.requireNonNull(patchedUser.contactEmail()).get();
                  update.contactEmail(
                      patchedContactEmail != null ? Email.of(patchedContactEmail) : null);
                }
                case UserDto.CONTACT_PHONE_NUMBER_KEY -> {
                  final String patchedPhoneNumber =
                      Objects.requireNonNull(patchedUser.contactPhoneNumber()).get();
                  update.contactPhone(
                      patchedPhoneNumber != null ? Phone.of(patchedPhoneNumber) : null);
                }
                case UserDto.ABOUT_KEY -> {
                  final String patchedAbout = Objects.requireNonNull(patchedUser.about()).get();
                  update.about(patchedAbout != null ? UserAbout.of(patchedAbout) : null);
                }
                case UserDto.SUMMARY_KEY -> {
                  final String patchedSummary = Objects.requireNonNull(patchedUser.summary()).get();
                  update.summary(patchedSummary != null ? UserSummary.of(patchedSummary) : null);
                }
                case UserDto.PROFILE_PICTURE_URL_KEY -> {
                  final URI patchedProfilePictureUrl =
                      Objects.requireNonNull(patchedUser.profilePictureUrl()).get();
                  update.profilePicture(
                      patchedProfilePictureUrl != null
                          ? Picture.of(patchedProfilePictureUrl)
                          : null);
                }
                default -> throw new IllegalStateException("Unexpected value: " + fieldName);
              }
            });
    return update.build();
  }

  @Nonnull
  UserFetchQuery toFetchQuery(@Nonnull String userId) {
    return doToFetchQuery(UserFetchRequest.ofDefault(userId), null);
  }

  @Nonnull
  UserFetchQuery toFetchQuery(
      @Nonnull UserFetchRequest request, @Nullable UserIdExt requesterUserId) {
    return doToFetchQuery(request, requesterUserId);
  }

  @Nonnull
  UserFetchOptions toFetchOptions(
      @Nonnull UserFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return doToFetchOptions(fetchOptionsDto, requesterUserId);
  }

  @Nonnull
  UserListQuery toListQuery(@Nonnull UserListRequest request) {
    final var query =
        UserListQuery.newBuilder(
            paginationRequestMapper.toDomain(request.paginationOptions(), UserCursor.class));

    // map filters
    final Builder<User> filters = Specification.newBuilder();

    if (!request.userIds().isEmpty()) {
      final Set<UserIdExt> userIds =
          idMapper.toDomainSkippingInvalid(request.userIds(), UserIdExt::of);
      filters.and(userIdIsIn(userIds));
    }
    if (request.fullNameContains() != null) {
      filters.and(userFullNameContains(request.fullNameContains()));
    }
    if (request.firstName() != null) {
      filters.and(userFirstNameIs(request.firstName()));
    }
    if (request.lastName() != null) {
      filters.and(userLastNameIs(request.lastName()));
    }
    if (request.emailVerified() != null) {
      filters.and(userEmailVerificationStatusIs(request.emailVerified()));
    }
    if (request.createdAfterOrAt() != null) {
      filters.and(userIsCreatedAfterOrAt(request.createdAfterOrAt()));
    }
    if (request.createdBefore() != null) {
      filters.and(userIsCreatedBefore(request.createdBefore()));
    }
    if (request.role() != null) {
      final UserRole userRole = userRoleMapper.toDomain(request.role());
      filters.and(userRoleIs(userRole));
    }

    query.andFilterBy(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      query.sortBy(sortRuleMapper.toDomain(request.sortRules(), this::mapSortRule));
    }

    // map optional fields
    query.fieldsToInclude(
        request.fieldsToInclude().stream()
            .map(this::mapListOptionalField)
            .collect(Collectors.toSet()));

    return query.build();
  }

  private @Nonnull UserFetchQuery doToFetchQuery(
      @Nonnull UserFetchRequest request, @Nullable UserIdExt requesterUserId) {
    final UserIdExt userId =
        idMapper.toDomainThrowingOnInvalid(
            request.userId(), UserIdExt::of, UserException::ofNotFound);
    return new UserFetchQuery(userId, doToFetchOptions(request.fetchOptions(), requesterUserId));
  }

  private @Nonnull UserFetchOptions doToFetchOptions(
      @Nonnull UserFetchOptionsDto fetchOptionsDto, @Nullable UserIdExt requesterUserId) {
    return UserFetchOptions.newBuilder()
        .fieldsToInclude(
            fetchOptionsDto.fieldsToInclude().stream()
                .map(this::mapFetchOptionalField)
                .collect(Collectors.toSet()))
        .requesterUserId(requesterUserId)
        .build();
  }

  private @Nonnull UserSortRule mapSortRule(
      @Nonnull UserSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final UserSortField userSortField =
        switch (sortFieldDto) {
          case LAST_NAME -> UserSortField.LAST_NAME;
          case CREATED_AT -> UserSortField.CREATED_AT;
        };
    return new UserSortRule(userSortField, sortDirection);
  }

  private @Nonnull UserFetchOptionalField mapFetchOptionalField(
      @Nonnull UserFetchOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case ROLES -> UserFetchOptionalField.ROLES;
      case EMAIL -> UserFetchOptionalField.EMAIL;
      case EMAIL_VERIFIED -> UserFetchOptionalField.EMAIL_VERIFIED;
      case CONTACT_EMAIL -> UserFetchOptionalField.CONTACT_EMAIL;
      case CONTACT_PHONE -> UserFetchOptionalField.CONTACT_PHONE;
      case ABOUT -> UserFetchOptionalField.ABOUT;
      case SUMMARY -> UserFetchOptionalField.SUMMARY;
      case PROFILE_PICTURE_URL -> UserFetchOptionalField.PROFILE_PICTURE_URL;
      case CAPABILITIES -> UserFetchOptionalField.CAPABILITIES;
    };
  }

  private @Nonnull UserListOptionalField mapListOptionalField(
      @Nonnull UserListOptionalFieldDto fieldDto) {
    return switch (fieldDto) {
      case ROLES -> UserListOptionalField.ROLES;
      case EMAIL -> UserListOptionalField.EMAIL;
      case EMAIL_VERIFIED -> UserListOptionalField.EMAIL_VERIFIED;
      case CONTACT_EMAIL -> UserListOptionalField.CONTACT_EMAIL;
      case CONTACT_PHONE -> UserListOptionalField.CONTACT_PHONE;
      case ABOUT -> UserListOptionalField.ABOUT;
      case SUMMARY -> UserListOptionalField.SUMMARY;
      case PROFILE_PICTURE_URL -> UserListOptionalField.PROFILE_PICTURE_URL;
    };
  }
}
