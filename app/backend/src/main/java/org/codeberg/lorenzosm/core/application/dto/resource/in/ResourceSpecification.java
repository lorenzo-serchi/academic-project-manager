/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.resource.in;

import jakarta.annotation.Nonnull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.domain.model.assignment.AssignmentId;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceId;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourcePath;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public sealed interface ResourceSpecification extends LeafSpecification<Resource> {

  static @Nonnull ByAssignmentIdIn resourceBelongsToAssignmentWithIdIn(
      @Nonnull Set<AssignmentId> ids) {
    return new ByAssignmentIdIn(ids);
  }

  static @Nonnull ByResourceIdIn resourceIdIs(@Nonnull ResourceId id) {
    return new ByResourceIdIn(Set.of(id));
  }

  static @Nonnull ByResourceIdIn resourceIdIsIn(@Nonnull Set<ResourceId> ids) {
    return new ByResourceIdIn(ids);
  }

  static @Nonnull ByMediaType resourceMediaTypeIs(@Nonnull String mediaType) {
    return new ByMediaType(mediaType);
  }

  static @Nonnull ByNameContains resourceNameContains(@Nonnull String substring) {
    return new ByNameContains(substring);
  }


  static @Nonnull ByPath resourcePathIs(@Nonnull ResourcePath path) {
    return new ByPath(path);
  }

  static @Nonnull ByParentFolderIs resourceParentFolderIs(@Nonnull ResourceId parentFolderId) {
    return new ByParentFolderIs(parentFolderId);
  }

  static @Nonnull ByRootOnly resourceRootStateIs(boolean value){
    return new ByRootOnly(value);
  }

  static @Nonnull ByCreatedAfterOrAt resourceIsCreatedAfterOrAt(@Nonnull Instant instant) {
    return new ByCreatedAfterOrAt(instant);
  }

  static @Nonnull ByCreatedBefore resourceIsCreatedBefore(@Nonnull Instant instant) {
    return new ByCreatedBefore(instant);
  }

  static @Nonnull BySpaceWhereUserIsMember userIsMemberOfTheSpaceOfTheResource(
      @Nonnull UserId userId) {
    return new BySpaceWhereUserIsMember(userId);
  }

  static @Nonnull ByPublished resourcePublishedStatusIs(boolean value) {
    return new ByPublished(value);
  }

  static @Nonnull ByPublished resourceIsPublished() {
    return new ByPublished(true);
  }

  static @Nonnull ByPublished resourceIsNotPublished() {
    return new ByPublished(false);
  }

  static @Nonnull ByCreator resourceIsCreatedBy(@Nonnull UserId userId) {
    return new ByCreator(userId);
  }

  static @Nonnull ByScoreGreaterThanOrEqualTo resourceAssignmentScoreIsGreaterThanOrEqualTo(
      @Nonnull BigDecimal value) {
    return new ByScoreGreaterThanOrEqualTo(value);
  }

  static @Nonnull ByScoreLessThan resourceAssignmentScoreIsLessThan(@Nonnull BigDecimal value) {
    return new ByScoreLessThan(value);
  }

  static @Nonnull ByResourceLabelIn resourceHasLabelIn(@Nonnull Set<LabelId> labelIds) {
    return new ByResourceLabelIn(labelIds);
  }

  static @Nonnull BySpaceWhereUserIsOrganizer userIsOrganizerOfTheSpaceOfTheResource(
      @Nonnull UserId userId) {
    return new BySpaceWhereUserIsOrganizer(userId);
  }

  static @Nonnull ByAssignmentWhereUserIsTeamMember userIsCandidateOfTheAssignmentOfTheResource(
      @Nonnull UserId userId) {
    return new ByAssignmentWhereUserIsTeamMember(userId);
  }

  static @Nonnull ByAssignmentWhereUserIsAdvisor userIsAdvisorOfTheAssignmentOfTheResource(
      @Nonnull UserId userId) {
    return new ByAssignmentWhereUserIsAdvisor(userId);
  }

  record ByAssignmentIdIn(@Nonnull Set<AssignmentId> ids) implements ResourceSpecification {}

  record ByResourceIdIn(@Nonnull Set<ResourceId> ids) implements ResourceSpecification {}

  record ByMediaType(@Nonnull String mediaType) implements ResourceSpecification {}

  record ByNameContains(@Nonnull String substring) implements ResourceSpecification {}

  record ByPath(@Nonnull ResourcePath path) implements ResourceSpecification {}

  record ByParentFolderIs(@Nonnull ResourceId parentFolderId) implements ResourceSpecification {}

  record ByRootOnly(boolean value) implements ResourceSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements ResourceSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements ResourceSpecification {}

  record ByPublished(boolean value) implements ResourceSpecification {}

  record ByCreator(@Nonnull UserId userId) implements ResourceSpecification {}

  record ByScoreGreaterThanOrEqualTo(@Nonnull BigDecimal value) implements ResourceSpecification {}

  record ByScoreLessThan(@Nonnull BigDecimal value) implements ResourceSpecification {}

  record ByResourceLabelIn(@Nonnull Set<LabelId> labelIds) implements ResourceSpecification {}

  record BySpaceWhereUserIsMember(@Nonnull UserId userId) implements ResourceSpecification {}

  record BySpaceWhereUserIsOrganizer(@Nonnull UserId userId) implements ResourceSpecification {}

  record ByAssignmentWhereUserIsTeamMember(@Nonnull UserId userId)
      implements ResourceSpecification {}

  record ByAssignmentWhereUserIsAdvisor(@Nonnull UserId userId) implements ResourceSpecification {}
}
