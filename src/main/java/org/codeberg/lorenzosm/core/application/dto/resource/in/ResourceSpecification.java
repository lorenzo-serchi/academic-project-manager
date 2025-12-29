/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.resource.in;

import jakarta.annotation.Nonnull;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public sealed interface ResourceSpecification extends LeafSpecification<Resource> {

  static @Nonnull ByResourceIdIn resourceIdIsIn(@Nonnull Set<ResourceId> ids) {
    return new ByResourceIdIn(ids);
  }

  static @Nonnull ByMediaType resourceMediaTypeIs(@Nonnull String mediaType) {
    return new ByMediaType(mediaType);
  }

  static @Nonnull ByNameContains resourceNameContains(@Nonnull String substring) {
    return new ByNameContains(substring);
  }

  static @Nonnull ByPublished resourceIsPublished() {
    return new ByPublished(true);
  }

  static @Nonnull ByPublished resourceIsNotPublished() {
    return new ByPublished(false);
  }

  static @Nonnull BySpaceWhereUserIsOrganizer userIsOrganizerOfTheSpaceOfTheResource(@Nonnull UserId userId) {
    return new BySpaceWhereUserIsOrganizer(userId);
  }

  static @Nonnull ByTaskWhereUserIsTeamMember userIsCandidateOfTheAssignmentOfTheResource(@Nonnull UserId userId) {
    return new ByTaskWhereUserIsTeamMember(userId);
  }

  static @Nonnull ByAssignmentWhereUserIsAdvisor userIsAdvisorOfTheAssignmentOfTheResource(@Nonnull UserId userId) {
    return new ByAssignmentWhereUserIsAdvisor(userId);
  }

  record ByResourceIdIn(@Nonnull Set<ResourceId> ids) implements ResourceSpecification {}

  record ByMediaType(@Nonnull String mediaType) implements ResourceSpecification {}

  record ByNameContains(@Nonnull String substring) implements ResourceSpecification {}

  record ByPublished(boolean value) implements ResourceSpecification {}

  record BySpaceWhereUserIsOrganizer(@Nonnull UserId userId) implements ResourceSpecification {}

  record ByTaskWhereUserIsTeamMember(@Nonnull UserId userId) implements ResourceSpecification {}

  record ByAssignmentWhereUserIsAdvisor(@Nonnull UserId userId) implements ResourceSpecification {}
}
