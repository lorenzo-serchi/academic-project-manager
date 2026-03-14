/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.announcement;

import static org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSpecification.announcementIdIs;
import static org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementSpecification.userIsMemberOfTheSpaceOfTheAnnouncement;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.common.adapters.rest.auth.AuthzUtils;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementCursor;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.CreateAnnouncementCommand;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.GetAnnouncementQuery;
import org.codeberg.lorenzosm.core.application.services.announcement.AnnouncementService;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;

// TODO: [security] extract to OPA, SpiceDB, or any other more manageable/performant solution.
@Dependent
class AnnouncementAuthorizationService {

  private final LoggedUser subject;
  private final AuthzUtils authzUtils;
  private final AnnouncementService announcementService;

  AnnouncementAuthorizationService(
      @Nonnull LoggedUser subject,
      @Nonnull AuthzUtils authzUtils,
      @Nonnull AnnouncementService announcementService) {
    this.subject = subject;
    this.authzUtils = authzUtils;
    this.announcementService = announcementService;
  }

  void authorizeCreate(@Nonnull CreateAnnouncementCommand command) {
    authzUtils.ensureOrganizerOfSpace(command.spaceId());
  }

  @Nonnull
  GetAnnouncementQuery authorizeGet(@Nonnull GetAnnouncementQuery query) {
    final Specification<Announcement> filters =
        addAuthorizationFilters(
            SpecificationBuilder.newBuilder(announcementIdIs(query.announcementId())));
    if (!announcementService.existsToSatisfy(filters)) {
      throw new ForbiddenException();
    }
    return query;
  }

  @Nonnull
  Query<Announcement, AnnouncementCursor> authorizeList(
      @Nonnull Query<Announcement, AnnouncementCursor> query) {
    final Specification<Announcement> authorizationFilters =
        addAuthorizationFilters(SpecificationBuilder.newBuilder());

    return Query.newBuilder(query)
        .filter(authorizationFilters)
        .build();
  }

  // policy for reading
  private @Nonnull Specification<Announcement> addAuthorizationFilters(
      @Nonnull SpecificationBuilder<Announcement> filters) {
    authzUtils.ensureAuthenticated();

    if (subject.isProfessor() || subject.isStudent()) {
      filters.and(userIsMemberOfTheSpaceOfTheAnnouncement(subject.getIdNonNull()));
    } else if (!subject.isAdmin()) {
      throw new ForbiddenException();
    }

    return filters.build();
  }
}
