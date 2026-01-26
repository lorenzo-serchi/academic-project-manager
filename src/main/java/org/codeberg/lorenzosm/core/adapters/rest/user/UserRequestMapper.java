/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.user;

import static org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.userEmailVerificationStatusIs;
import static org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.userFirstNameIs;
import static org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.userFullNameContains;
import static org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.userIdIsIn;
import static org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.userIsCreatedAfterOrAt;
import static org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.userIsCreatedBefore;
import static org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.userLastNameIs;
import static org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.userRoleIs;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.net.URI;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.exceptions.RestException;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.PaginationRequestMapper;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.SortRuleMapper;
import org.codeberg.lorenzosm.common.adapters.rest.util.JsonPatchUtil;
import org.codeberg.lorenzosm.common.application.dto.in.Pagination;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SingletonSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.core.adapters.rest.user.dto.DeleteUserRequest;
import org.codeberg.lorenzosm.core.adapters.rest.user.dto.GetUserRequest;
import org.codeberg.lorenzosm.core.adapters.rest.user.dto.ListUsersRequest;
import org.codeberg.lorenzosm.core.adapters.rest.user.dto.UserSortRuleDto.UserSortFieldDto;
import org.codeberg.lorenzosm.core.application.dto.user.in.DeleteUserCommand;
import org.codeberg.lorenzosm.core.application.dto.user.in.GetUserQuery;
import org.codeberg.lorenzosm.core.application.dto.user.in.UpdateUserCommand;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserSortRule;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserSortRule.UserSortField;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserDto;
import org.codeberg.lorenzosm.core.application.mappers.UserRoleMapper;
import org.codeberg.lorenzosm.core.domain.model.user.Email;
import org.codeberg.lorenzosm.core.domain.model.user.Phone;
import org.codeberg.lorenzosm.core.domain.model.user.Picture;
import org.codeberg.lorenzosm.core.domain.model.user.Role;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserAbout;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserSummary;
import org.codeberg.lorenzosm.core.domain.model.user.exceptions.UserNotFoundException;

@Dependent
class UserRequestMapper {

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
  UpdateUserCommand toCommand(@Nonnull UserDto existing, @Nonnull JsonMergePatch jsonMergePatch) {
    final UserDto desired = jsonPatchUtil.mergePatchDto(existing, jsonMergePatch, UserDto.class);

    final var update = UpdateUserCommand.newBuilder(UserId.of(existing.id()));

    if (!Objects.equals(desired.id(), existing.id())) {
      throw RestException.ofImmutableField(UserDto.ID_KEY);
    }
    if (!Objects.equals(desired.firstName(), existing.firstName())) {
      throw RestException.ofImmutableField(UserDto.FIRST_NAME_KEY);
    }
    if (!Objects.equals(desired.lastName(), existing.lastName())) {
      throw RestException.ofImmutableField(UserDto.LAST_NAME_KEY);
    }
    if (!Objects.equals(desired.email(), existing.email())) {
      throw RestException.ofImmutableField(UserDto.EMAIL_KEY);
    }
    if (!Objects.equals(desired.username(), existing.username())) {
      throw RestException.ofImmutableField(UserDto.USERNAME_KEY);
    }
    if (!Objects.equals(desired.emailVerified(), existing.emailVerified())) {
      throw RestException.ofImmutableField(UserDto.EMAIL_VERIFIED_KEY);
    }
    if (!Objects.equals(desired.createdAt(), existing.createdAt())) {
      throw RestException.ofImmutableField(UserDto.CREATED_AT_KEY);
    }

    if (!Objects.equals(desired.about(), existing.about())) {
      final String desiredAbout = desired.about();
      if (desiredAbout != null) {
        update.about(UserAbout.of(desiredAbout));
      } else {
        update.about(null);
      }
    }
    if (!Objects.equals(desired.summary(), existing.summary())) {
      final String desiredSummary = desired.summary();
      if (desiredSummary != null) {
        update.summary(UserSummary.of(desiredSummary));
      } else {
        update.summary(null);
      }
    }
    if (!Objects.equals(desired.profilePictureUrl(), existing.profilePictureUrl())) {
      final URI desiredProfilePictureUrl = desired.profilePictureUrl();
      if (desiredProfilePictureUrl != null) {
        update.profilePicture(Picture.of(desiredProfilePictureUrl));
      } else {
        update.profilePicture(null);
      }
    }
    if (!Objects.equals(desired.contactEmail(), existing.contactEmail())) {
      final String desiredContactEmail = desired.contactEmail();
      if (desiredContactEmail != null) {
        update.contactEmail(Email.of(desiredContactEmail));
      } else {
        update.contactEmail(null);
      }
    }
    if (!Objects.equals(desired.contactPhoneNumber(), existing.contactPhoneNumber())) {
      final String desiredContactPhoneNumber = desired.contactPhoneNumber();
      if (desiredContactPhoneNumber != null) {
        update.contactPhone(Phone.of(desiredContactPhoneNumber));
      } else {
        update.contactPhone(null);
      }
    }

    return update.build();
  }

  @Nonnull
  GetUserQuery toQuery(@Nonnull GetUserRequest request) {
    final UserId userId =
        idMapper.toDomainThrowingOnInvalid(
            request.userId(), UserId::of, UserNotFoundException::new);
    return new GetUserQuery(userId);
  }

  @Nonnull
  Query<User> toQuery(@Nonnull ListUsersRequest request) {
    final var query = Query.<User>newBuilder();

    // map filters
    final SpecificationBuilder<User> filters = SpecificationBuilder.newBuilder();

    if (!request.userIds().isEmpty()) {
      final Set<UserId> userIds = idMapper.toDomainSkippingInvalid(request.userIds(), UserId::of);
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
      final Role role = userRoleMapper.toDomain(request.role());
      filters.and(userRoleIs(role));
    }

    query.filter(filters.build());

    // map sorting
    if (!request.sortRules().isEmpty()) {
      final SortRule<User> sortRule =
          sortRuleMapper.toDomain(request.sortRules(), UserSortFieldDto.class, this::mapSortRule);
      if (sortRule != null) {
        query.sortBy(sortRule);
      }
    }

    // map pagination
    final Pagination pagination = paginationRequestMapper.toQuery(request.paginationRequest());
    query.pagination(pagination);

    return query.build();
  }

  @Nonnull
  DeleteUserCommand toCommand(@Nonnull DeleteUserRequest request) {
    return new DeleteUserCommand(UserId.of(request.userId()));
  }

  private @Nonnull SingletonSortRule<User> mapSortRule(
      @Nonnull UserSortFieldDto sortFieldDto, @Nonnull SortDirection sortDirection) {
    final UserSortField userSortField =
        switch (sortFieldDto) {
          case LAST_NAME -> UserSortField.LAST_NAME;
          case CREATED_AT -> UserSortField.CREATED_AT;
        };
    return new UserSortRule(userSortField, sortDirection);
  }
}
