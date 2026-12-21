/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceIsDiscoverable;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.spaceIsNotDiscoverable;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.userIsMemberOfTheSpace;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification.userIsOrganizerOfTheSpace;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.AuthzUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.AnnouncementAuthorizationService;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.FaqAuthorizationService;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.LabelAuthorizationService;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.SpaceMemberAuthorizationService;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.TaskAuthorizationService;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team.TeamAuthorizationService;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceCapabilityCategory;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceCapabilities.MembershipCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceCapabilities.UpdateCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacestatistic.in.SpaceStatisticsFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.SpaceService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class SpaceAuthorizationService {

  private final SpaceMemberAuthorizationService spaceMemberAuthorizationService;
  private final LabelAuthorizationService labelAuthorizationService;
  private final TaskAuthorizationService taskAuthorizationService;
  private final TeamAuthorizationService teamAuthorizationService;
  private final AnnouncementAuthorizationService announcementAuthorizationService;
  private final FaqAuthorizationService faqAuthorizationService;
  private final SpaceService spaceService;
  private final UserIdentity subject;
  private final AuthzUtils authzUtils;

  @Inject
  SpaceAuthorizationService(
      @Nonnull SpaceMemberAuthorizationService spaceMemberAuthorizationService,
      @Nonnull LabelAuthorizationService labelAuthorizationService,
      @Nonnull TaskAuthorizationService taskAuthorizationService,
      @Nonnull TeamAuthorizationService teamAuthorizationService,
      @Nonnull AnnouncementAuthorizationService announcementAuthorizationService,
      @Nonnull FaqAuthorizationService faqAuthorizationService,
      @Nonnull SpaceService spaceService,
      @Nonnull UserIdentity subject,
      @Nonnull AuthzUtils authzUtils) {
    this.spaceMemberAuthorizationService = spaceMemberAuthorizationService;
    this.labelAuthorizationService = labelAuthorizationService;
    this.taskAuthorizationService = taskAuthorizationService;
    this.teamAuthorizationService = teamAuthorizationService;
    this.announcementAuthorizationService = announcementAuthorizationService;
    this.faqAuthorizationService = faqAuthorizationService;
    this.spaceService = spaceService;
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  @Nonnull
  UserIdExt authorizeSpaceCreation() {
    return doAuthorizeSpaceCreation();
  }

  @Nonnull
  UserIdExt authorizeSpaceUpdate(@Nonnull SpaceDto space) {
    return doAuthorizeSpaceWrite(
        SpaceIdExt.of(space.id()), space.organizer() != null ? space.organizer().get() : null);
  }

  void authorizeSpaceTombstoning(@Nonnull SpaceIdExt spaceId) {
    doAuthorizeSpaceWrite(spaceId, null);
  }

  @Nonnull
  SpaceFetchQuery authorizeSpaceFetchQuery(@Nonnull SpaceFetchQuery query) {
    if (!spaceService.existsToSatisfy(spaceIdIs(query.spaceId()).and(getAuthorizationFilters()))) {
      throw new ForbiddenException();
    }
    return new SpaceFetchQuery(
        query.spaceId(),
        SpaceFetchOptions.newBuilder(query.fetchOptions())
            .fieldsToInclude(filterUnauthorizedFetchFields(query.fetchOptions().fieldsToInclude()))
            .build());
  }

  @Nonnull
  SpaceListQuery authorizeSpaceListQuery(@Nonnull SpaceListQuery query) {
    return SpaceListQuery.newBuilder(query)
        .andFilterBy(getAuthorizationFilters())
        .fieldsToInclude(filterUnauthorizedListFields(query.fieldsToInclude()))
        .build();
  }

  @Nonnull
  SpaceStatisticsFetchQuery authorizeSpaceStatisticsFetchQuery(
      @Nonnull SpaceStatisticsFetchQuery query) {
    return doAuthorizeSpaceStatisticsFetchQuery(query);
  }

  @Nonnull
  AuthzCapability getSpaceCreationCapability() {
    return AuthzCapability.fromAuthzAssertion(this::authorizeSpaceCreation);
  }

  @Nonnull
  SpaceCapabilities<AuthzCapability> getAuthzCapabilities(
      @Nonnull SpaceIdExt spaceId,
      @Nullable SpaceDto spaceDto,
      @Nonnull Set<SpaceCapabilityCategory> capabilityCategoriesToInclude) {
    return new SpaceCapabilities<>(
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.MEMBERSHIP)
            ? getMembershipCapabilities()
            : null,
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.UPDATE)
            ? getUpdateCapabilities(
                spaceId,
                spaceDto != null
                    ? spaceDto.organizer() != null ? spaceDto.organizer().get() : null
                    : null)
            : null,
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.LABEL)
            ? labelAuthorizationService.isLabelCreationAuthorized(spaceId)
            : null,
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.TASK)
            ? taskAuthorizationService.isTaskCreationAuthorized()
            : null,
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.TASK)
            ? taskAuthorizationService.isTaskCreationAuthorized()
            : null,
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.TEAM)
            ? teamAuthorizationService.isTeamCreationAuthorized()
            : null,
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.ANNOUNCEMENT)
            ? announcementAuthorizationService.isAnnouncementCreationAuthorized(spaceId)
            : null,
        capabilityCategoriesToInclude.contains(SpaceCapabilityCategory.FAQ)
            ? faqAuthorizationService.isFaqCreationAuthorized(spaceId)
            : null);
  }

  private @Nonnull MembershipCapabilities<AuthzCapability> getMembershipCapabilities() {
    final AuthzCapability creationCapability =
        spaceMemberAuthorizationService.isCreationAuthorized();
    return new MembershipCapabilities<>(
        creationCapability, creationCapability, AuthzCapability.ofGranted());
  }

  private @Nonnull UpdateCapabilities<AuthzCapability> getUpdateCapabilities(
      @Nonnull SpaceIdExt spaceId, @Nullable UserDto spaceOrganizer) {
    final AuthzCapability writeCapability =
        AuthzCapability.fromAuthzAssertion(() -> doAuthorizeSpaceWrite(spaceId, spaceOrganizer));
    return new UpdateCapabilities<>(
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability,
        writeCapability);
  }

  // write policy
  private @Nonnull UserIdExt doAuthorizeSpaceCreation() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  /** <strong>Performance note</strong>: 0-1 queries are performed. */
  private @Nonnull UserIdExt doAuthorizeSpaceWrite(
      @Nonnull SpaceIdExt spaceId, @Nullable UserDto spaceOrganizer) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    if (spaceOrganizer != null) {
      if (!subject.hasId(spaceOrganizer.id())) {
        throw new ForbiddenException();
      }
    } else {
      if (!spaceService.existsToSatisfy(
          spaceIdIs(spaceId).and(userIsOrganizerOfTheSpace(subjectId)))) {
        throw new ForbiddenException();
      }
    }
    return subjectId;
  }

  // FIXME [deletion] [security] tombstoned spaces should be hidden by default (same for other
  //  entities)
  // read policy
  private @Nonnull Specification<Space> getAuthorizationFilters() {
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor() || subject.isStudent()) {
      return userIsMemberOfTheSpace(subject.getIdNonNull()).when(spaceIsNotDiscoverable());
    } else if (subject.isAnonymous()) {
      return spaceIsDiscoverable();
    } else {
      throw new ForbiddenException();
    }
  }

  private @Nonnull Set<SpaceListOptionalField> filterUnauthorizedListFields(
      @Nonnull Set<SpaceListOptionalField> fieldsToInclude) {
    if (subject.isAdmin() || subject.isProfessor()) {
      // FIXME [security] a professor can view fields they are unauthorized to view from spaces
      //  they are not an organizer of (e.g., stats about another space)
      return fieldsToInclude;
    } else {
      return fieldsToInclude.stream()
          .filter(
              fieldToInclude ->
                  switch (fieldToInclude) {
                    case MEMBERSHIP, ORGANIZER -> true;
                    default -> false;
                  })
          .collect(Collectors.toSet());
    }
  }

  private @Nonnull Set<SpaceFetchOptionalField> filterUnauthorizedFetchFields(
      @Nonnull Set<SpaceFetchOptionalField> fieldsToInclude) {
    if (subject.isAdmin() || subject.isProfessor()) {
      // FIXME [security] a professor can view fields they are unauthorized to view from spaces
      //  they are not an organizer of (e.g., stats about another space)
      return fieldsToInclude;
    } else {
      return fieldsToInclude.stream()
          .filter(
              fieldToInclude ->
                  switch (fieldToInclude) {
                    case MEMBERSHIP,
                        ORGANIZER,
                        MEMBERSHIP_CAPABILITIES,
                        UPDATE_CAPABILITIES,
                        LABEL_CAPABILITIES,
                        TASK_CAPABILITIES,
                        TEAM_CAPABILITIES,
                        ANNOUNCEMENT_CAPABILITIES,
                        FAQ_CAPABILITIES ->
                        true;
                    default -> false;
                  })
          .collect(Collectors.toSet());
    }
  }

  private @Nonnull SpaceStatisticsFetchQuery doAuthorizeSpaceStatisticsFetchQuery(
      @Nonnull SpaceStatisticsFetchQuery query) {
    if (!subject.isAdmin()) {
      if (subject.isProfessor()) {
        authzUtils.assertSubjectIsOrganizerOfSpace(query.spaceId());
      } else {
        throw new ForbiddenException();
      }
    }
    return query;
  }
}
