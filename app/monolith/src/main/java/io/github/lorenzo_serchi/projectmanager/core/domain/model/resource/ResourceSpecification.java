/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resource;

import jakarta.annotation.Nonnull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public sealed interface ResourceSpecification extends LeafSpecification<Resource> {

  // TODO [feature] add specification for status (archived, deleted, ...)

  static @Nonnull ByIdIn resourceIdIs(@Nonnull ResourceIdExt id) {
    return new ByIdIn(Set.of(id));
  }

  static @Nonnull ByIdIn resourceIdIsIn(@Nonnull Set<ResourceIdExt> ids) {
    return new ByIdIn(ids);
  }

  static @Nonnull ByDbIdIn resourceIs(@Nonnull Resource resource) {
    return new ByDbIdIn(Set.of(resource.getIdNonNull()));
  }

  /**
   * The resource DB identifier must belong to the provided {@code resourceDbIds}. {@code null}
   * values are supported.
   */
  static @Nonnull ByDbIdIn resourceDbIdIsIn(@Nonnull Set<Long> resourceDbIds) {
    return new ByDbIdIn(Collections.unmodifiableSet(new HashSet<>(resourceDbIds)));
  }

  static @Nonnull ByTombstoned resourceIsTombstoned() {
    return new ByTombstoned(true);
  }

  static @Nonnull ByTextSearch resourceMatchesTextSearchQuery(@Nonnull String textSearchQuery) {
    return new ByTextSearch(textSearchQuery);
  }

  static @Nonnull ByMediaType resourceMediaTypeIs(@Nonnull String mediaType) {
    return new ByMediaType(mediaType);
  }

  static @Nonnull ByFolderType resourceIsTrashFolder() {
    return new ByFolderType(FolderType.TRASH);
  }

  static @Nonnull ByFolderType resourceIsHomeFolder() {
    return new ByFolderType(FolderType.HOME);
  }

  static @Nonnull ByFolderType resourceIsArchiveFolder() {
    return new ByFolderType(FolderType.ARCHIVE);
  }

  static @Nonnull ByName resourceNameIs(@Nonnull ResourceName value) {
    return new ByName(value);
  }

  static @Nonnull ByNameContains resourceNameContains(@Nonnull String substring) {
    return new ByNameContains(substring);
  }

  static @Nonnull ByPath resourcePathIs(@Nonnull ResourcePath path) {
    return new ByPath(path);
  }

  static @Nonnull ByFullPathIn resourceFullPathIs(@Nonnull ResourcePath fullPath) {
    return new ByFullPathIn(Set.of(fullPath));
  }

  static @Nonnull ByFullPathIn resourceFullPathIsIn(@Nonnull Set<ResourcePath> fullPaths) {
    return new ByFullPathIn(fullPaths);
  }

  static @Nonnull ByCreatedAfterOrAt resourceIsCreatedAfterOrAt(@Nonnull Instant instant) {
    return new ByCreatedAfterOrAt(instant);
  }

  static @Nonnull ByCreatedBefore resourceIsCreatedBefore(@Nonnull Instant instant) {
    return new ByCreatedBefore(instant);
  }

  static @Nonnull ByAssignment resourceAssignmentScoreIsGreaterThanOrEqualTo(
      @Nonnull BigDecimal value) {
    return new ByAssignment(AssignmentSpecification.assignmentScoreIsGreaterThanOrEqualTo(value));
  }

  static @Nonnull ByAssignment resourceAssignmentScoreIsLessThan(@Nonnull BigDecimal value) {
    return new ByAssignment(AssignmentSpecification.assignmentScoreIsLessThan(value));
  }

  static @Nonnull ByAssignedLabel resourceHasLabelInHierarchyOfLabelWithIdIn(
      @Nonnull Set<LabelIdExt> labelIds) {
    return new ByAssignedLabel(LabelSpecification.labelIdIsIn(labelIds));
  }

  static @Nonnull ByAncestorOf resourceIsAncestorOf(
      @Nonnull Specification<Resource> descendantSpecification) {
    return new ByAncestorOf(descendantSpecification);
  }

  static @Nonnull ByAncestorOf resourceIsAncestorOf(@Nonnull Resource resource) {
    return new ByAncestorOf(resourceIs(resource));
  }

  static @Nonnull ByAncestorOfAnyOrEqualTo resourceIsAncestorOfOrEqualTo(
      @Nonnull Specification<Resource> descendantSpecification) {
    return new ByAncestorOfAnyOrEqualTo(descendantSpecification);
  }

  static @Nonnull ByDescendantOf resourceIsDescendantOf(
      @Nonnull Specification<Resource> ancestorSpecification) {
    return new ByDescendantOf(ancestorSpecification);
  }

  static @Nonnull ByDescendantOf resourceIsDescendantOf(@Nonnull Resource resource) {
    return new ByDescendantOf(resourceIs(resource));
  }

  static @Nonnull ByDescendantOfAnyOrEqualTo resourceIsDescendantOfOrEqualTo(
      @Nonnull Specification<Resource> ancestorSpecification) {
    return new ByDescendantOfAnyOrEqualTo(ancestorSpecification);
  }

  static @Nonnull ByParent resourceParentFolderHasId(@Nonnull ResourceIdExt parentFolderId) {
    return new ByParent(resourceIdIs(parentFolderId));
  }

  static @Nonnull ByParentDbIdIn resourceIsChildOf(@Nonnull Resource resource) {
    return new ByParentDbIdIn(Set.of(resource.getIdNonNull()));
  }

  static @Nonnull ByParentDbIdIn resourceParentDbIdIsIn(@Nonnull Set<Long> parentDbIds) {
    return new ByParentDbIdIn(Set.copyOf(parentDbIds));
  }

  static @Nonnull ByParentDbIdIn parentFolderIs(@Nonnull Resource resource) {
    return new ByParentDbIdIn(Set.of(resource.getIdNonNull()));
  }

  static @Nonnull ByRoot resourceRootStateIs(boolean value) {
    return new ByRoot(value);
  }

  static @Nonnull ByAssignment resourceAssignmentIdIsIn(
      @Nonnull Set<AssignmentIdExt> assignmentIds) {
    return new ByAssignment(AssignmentSpecification.assignmentIdIsIn(assignmentIds));
  }

  static @Nonnull ByAssignment resourcePublishedStatusIs(boolean value) {
    return new ByAssignment(AssignmentSpecification.assignmentPublishedStatusIs(value));
  }

  static @Nonnull ByAssignment resourceIsPublished() {
    return new ByAssignment(AssignmentSpecification.assignmentIsPublished());
  }

  static @Nonnull ByAssignment resourceIsNotPublished() {
    return new ByAssignment(AssignmentSpecification.assignmentIsNotPublished());
  }

  static @Nonnull ByAssignment userIsCandidateOfTheAssignmentOfTheResource(
      @Nonnull UserIdExt userId) {
    return new ByAssignment(AssignmentSpecification.userIsAssignedCandidate(userId));
  }

  static @Nonnull ByAssignment userIsAdvisorOfTheAssignmentOfTheResource(
      @Nonnull UserIdExt userId) {
    return new ByAssignment(AssignmentSpecification.userIsAdvising(userId));
  }

  static @Nonnull ByAssignmentDbIdIn resourceAssignmentIs(@Nonnull Assignment assignment) {
    return new ByAssignmentDbIdIn(Set.of(assignment.getIdNonNull()));
  }

  static @Nonnull ByCreator resourceIsCreatedBy(@Nonnull UserIdExt userId) {
    return new ByCreator(SpaceMemberSpecification.spaceMemberUserIdIs(userId));
  }

  static @Nonnull BySpace userIsMemberOfTheSpaceOfTheResource(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsMemberOfTheSpace(userId));
  }

  static @Nonnull BySpace userIsOrganizerOfTheSpaceOfTheResource(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsOrganizerOfTheSpace(userId));
  }

  record ByIdIn(@Nonnull Set<ResourceIdExt> ids) implements ResourceSpecification {}

  record ByDbIdIn(@Nonnull Set<Long> resourceDbIds) implements ResourceSpecification {}

  record ByTombstoned(boolean value) implements ResourceSpecification {}

  record ByTextSearch(@Nonnull String value) implements ResourceSpecification {}

  record ByMediaType(@Nonnull String mediaType) implements ResourceSpecification {}

  record ByFolderType(@Nonnull FolderType type) implements ResourceSpecification {}

  record ByName(@Nonnull ResourceName value) implements ResourceSpecification {}

  record ByNameContains(@Nonnull String substring) implements ResourceSpecification {}

  record ByPath(@Nonnull ResourcePath path) implements ResourceSpecification {}

  record ByFullPathIn(@Nonnull Set<ResourcePath> fullPaths) implements ResourceSpecification {}

  record ByCreatedAfterOrAt(@Nonnull Instant instant) implements ResourceSpecification {}

  record ByCreatedBefore(@Nonnull Instant instant) implements ResourceSpecification {}

  record ByAssignedLabel(@Nonnull Specification<Label> labelSpecification)
      implements ResourceSpecification {}

  record ByAncestorOf(@Nonnull Specification<Resource> descendantSpecification)
      implements ResourceSpecification {}

  record ByAncestorOfAnyOrEqualTo(@Nonnull Specification<Resource> descendantSpecification)
      implements ResourceSpecification {}

  record ByDescendantOf(@Nonnull Specification<Resource> ancestorSpecification)
      implements ResourceSpecification {}

  record ByDescendantOfAnyOrEqualTo(@Nonnull Specification<Resource> ancestorSpecification)
      implements ResourceSpecification {}

  record ByParent(@Nonnull Specification<Resource> parentSpecification)
      implements ResourceSpecification {}

  record ByParentDbIdIn(@Nonnull Set<Long> parentDbIds) implements ResourceSpecification {}

  record ByRoot(boolean value) implements ResourceSpecification {}

  record ByAssignment(@Nonnull Specification<Assignment> assignmentSpecification)
      implements ResourceSpecification {}

  record ByAssignmentDbIdIn(@Nonnull Set<Long> assignmentDbIds) implements ResourceSpecification {}

  record ByCreator(@Nonnull Specification<SpaceMember> spaceMemberSpecification)
      implements ResourceSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification)
      implements ResourceSpecification {}
}
