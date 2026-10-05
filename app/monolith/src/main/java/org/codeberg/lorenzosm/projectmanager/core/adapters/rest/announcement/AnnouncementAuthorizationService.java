/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.announcement;

import static org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.AnnouncementSpecification.announcementIdIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.AnnouncementSpecification.userIsMemberOfTheSpaceOfTheAnnouncement;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.AnnouncementSpecification.userIsOrganizerOfTheSpaceOfTheAnnouncement;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.auth.AuthzUtils;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.auth.UserIdentity;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.AuthzCapability;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.Tombstoned;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.announcement.in.command.AnnouncementCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.announcement.in.query.AnnouncementListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.announcement.out.AnnouncementCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.announcement.out.AnnouncementDto;
import org.codeberg.lorenzosm.projectmanager.core.application.services.AnnouncementService;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.AnnouncementIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class AnnouncementAuthorizationService {

  private final UserIdentity subject;
  private final AuthzUtils authzUtils;
  private final AnnouncementService announcementService;

  AnnouncementAuthorizationService(
      @Nonnull UserIdentity subject,
      @Nonnull AuthzUtils authzUtils,
      @Nonnull AnnouncementService announcementService) {
    this.subject = subject;
    this.authzUtils = authzUtils;
    this.announcementService = announcementService;
  }

  @Nonnull
  UserIdExt authorizeAnnouncementCreation(@Nonnull AnnouncementCreationCommand command) {
    return doAuthorizeAnnouncementCreation(command.spaceId());
  }

  @Nonnull
  UserIdExt authorizeAnnouncementUpdate(@Nonnull AnnouncementDto announcement) {
    return doAuthorizeAnnouncementWrite(AnnouncementIdExt.of(announcement.id()));
  }

  void authorizeAnnouncementTombstoning(@Nonnull AnnouncementIdExt announcementId) {
    doAuthorizeAnnouncementWrite(announcementId);
  }

  @Nonnull
  AnnouncementFetchQuery authorizeAnnouncementFetchQuery(@Nonnull AnnouncementFetchQuery query) {
    if (!announcementService.existsToSatisfy(
        announcementIdIs(query.announcementId()).and(getAuthorizationFilters()),
        Tombstoned.EXCLUDE)) {
      throw new ForbiddenException();
    }
    return query;
  }

  @Nonnull
  AnnouncementListQuery authorizeAnnouncementListQuery(@Nonnull AnnouncementListQuery query) {
    return AnnouncementListQuery.newBuilder(query).andFilterBy(getAuthorizationFilters()).build();
  }

  public @Nonnull AuthzCapability isAnnouncementCreationAuthorized(@Nonnull SpaceIdExt spaceId) {
    return AuthzCapability.fromAuthzAssertion(() -> doAuthorizeAnnouncementCreation(spaceId));
  }

  /** <strong>Performance note</strong>: 0-1 queries are performed */
  @Nonnull
  AnnouncementCapabilities<AuthzCapability> getAuthzCapabilities(
      @Nonnull AnnouncementDto announcement) {
    final AuthzCapability writeCapability =
        AuthzCapability.fromAuthzAssertion(
            () -> doAuthorizeAnnouncementWrite(AnnouncementIdExt.of(announcement.id())));
    return new AnnouncementCapabilities<>(writeCapability, writeCapability, writeCapability);
  }

  // write policy
  /** <strong>Performance note</strong>: 0-1 queries are performed */
  private @Nonnull UserIdExt doAuthorizeAnnouncementCreation(@Nonnull SpaceIdExt spaceId) {
    return authzUtils.assertSubjectIsOrganizerOfSpace(spaceId);
  }

  /** <strong>Performance note</strong>: 0-1 queries is performed */
  private @Nonnull UserIdExt doAuthorizeAnnouncementWrite(
      @Nonnull AnnouncementIdExt announcementId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    if (!announcementService.existsToSatisfy(
        announcementIdIs(announcementId)
            .and(userIsOrganizerOfTheSpaceOfTheAnnouncement(subjectId)))) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  // read policy
  private @Nonnull Specification<Announcement> getAuthorizationFilters() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor() || subject.isStudent()) {
      return userIsMemberOfTheSpaceOfTheAnnouncement(subjectId);
    } else {
      throw new ForbiddenException();
    }
  }
}
