/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.label;

import jakarta.annotation.Nonnull;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public sealed interface LabelSpecification extends LeafSpecification<Label> {

  static @Nonnull ByIdIn labelIdIs(@Nonnull LabelIdExt labelId) {
    return new ByIdIn(Set.of(labelId));
  }

  static @Nonnull ByIdIn labelIdIsIn(@Nonnull Set<LabelIdExt> labelIds) {
    return new ByIdIn(labelIds);
  }

  static @Nonnull ByIdNotIn labelIdIsNotIn(@Nonnull Set<LabelIdExt> labelIds) {
    return new ByIdNotIn(labelIds);
  }

  static @Nonnull ByDbIdIn labelIs(@Nonnull Label label) {
    return new ByDbIdIn(Set.of(label.getIdNonNull()));
  }

  /**
   * The label DB identifier must belong to the provided {@code labelDbIds}. {@code null} values are
   * supported.
   */
  static @Nonnull ByDbIdIn labelDbIdIsIn(@Nonnull Set<Long> labelDbIds) {
    return new ByDbIdIn(Collections.unmodifiableSet(new HashSet<>(labelDbIds)));
  }

  static @Nonnull ByTombstoned labelIsTombstoned() {
    return new ByTombstoned(true);
  }

  static @Nonnull ByTombstoned labelIsNotTombstoned() {
    return new ByTombstoned(false);
  }

  static @Nonnull ByName labelHasName(@Nonnull LabelName value) {
    return new ByName(value);
  }

  static @Nonnull ByNameContains labelNameContains(@Nonnull String substring) {
    return new ByNameContains(substring);
  }

  static @Nonnull ByDescendantOf labelIsDescendantOf(@Nonnull Label label) {
    return new ByDescendantOf(LabelSpecification.labelIs(label));
  }

  static @Nonnull ByDescendantOf labelIsDescendantOf(
      @Nonnull Specification<Label> labelSpecification) {
    return new ByDescendantOf(labelSpecification);
  }

  static @Nonnull ByAncestorOf labelIsAncestorOf(@Nonnull Label label) {
    return new ByAncestorOf(LabelSpecification.labelIs(label));
  }

  static @Nonnull ByParent labelHasParentWithId(@Nonnull LabelIdExt parentId) {
    return new ByParent(LabelSpecification.labelIdIs(parentId));
  }

  static @Nonnull ByParentDbIdIn parentLabelHasDbIdIn(@Nonnull Set<Long> ids) {
    return new ByParentDbIdIn(ids);
  }

  static @Nonnull ByRoot labelHasParent(boolean value) {
    return new ByRoot(value);
  }

  static @Nonnull ByAssignedToTopic labelIsAssignedToTopic(@Nonnull Topic topic) {
    return new ByAssignedToTopic(TopicSpecification.topicIs(topic));
  }

  static @Nonnull ByAssignedToFaq labelIsAssignedToFaq(@Nonnull Faq faq) {
    return new ByAssignedToFaq(FaqSpecification.faqIs(faq));
  }

  static @Nonnull ByAssignedToResource labelIsAssignedToResource(@Nonnull Resource resource) {
    return new ByAssignedToResource(ResourceSpecification.resourceIs(resource));
  }

  static @Nonnull ByAssignedToTask labelIsAssignedToTask(@Nonnull Task task) {
    return new ByAssignedToTask(TaskSpecification.taskIs(task));
  }

  static @Nonnull ByAssignedToTask labelIsAssignedToTaskOfAssignment(
      @Nonnull Assignment assignment) {
    return new ByAssignedToTask(TaskSpecification.taskAssignmentIs(assignment));
  }

  static @Nonnull BySpace spaceOfTheLabelHasId(@Nonnull SpaceIdExt spaceId) {
    return new BySpace(SpaceSpecification.spaceIdIs(spaceId));
  }

  static @Nonnull BySpace userIsOrganizerOfTheSpaceOfTheLabel(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsOrganizerOfTheSpace(userId));
  }

  static @Nonnull BySpace userIsMemberOfTheSpaceOfTheLabel(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsMemberOfTheSpace(userId));
  }

  static @Nonnull BySpaceDbIdIn spaceOfTheLabelIs(@Nonnull Space space) {
    // FIXME [performance] this results in a subquery, when the db identifier of the space can be
    //  accessed directly on the Label (fk)
    return new BySpaceDbIdIn(Set.of(space.getIdNonNull()));
  }

  record ByIdIn(@Nonnull Set<LabelIdExt> ids) implements LabelSpecification {}

  record ByIdNotIn(@Nonnull Set<LabelIdExt> ids) implements LabelSpecification {}

  record ByDbIdIn(@Nonnull Set<Long> labelDbIds) implements LabelSpecification {}

  record ByTombstoned(boolean value) implements LabelSpecification {}

  record ByName(@Nonnull LabelName value) implements LabelSpecification {}

  record ByNameContains(@Nonnull String substring) implements LabelSpecification {}

  record ByAncestorOf(@Nonnull Specification<Label> descendantSpecification)
      implements LabelSpecification {}

  record ByDescendantOf(@Nonnull Specification<Label> ancestorSpecification)
      implements LabelSpecification {}

  record ByParent(@Nonnull Specification<Label> parentSpecification)
      implements LabelSpecification {}

  record ByParentDbIdIn(@Nonnull Set<Long> parentDbIds) implements LabelSpecification {}

  record ByRoot(boolean value) implements LabelSpecification {}

  record ByAssignedToTopic(@Nonnull Specification<Topic> topicSpecification)
      implements LabelSpecification {}

  record ByAssignedToFaq(@Nonnull Specification<Faq> faqSpecification)
      implements LabelSpecification {}

  record ByAssignedToResource(@Nonnull Specification<Resource> resourceSpecification)
      implements LabelSpecification {}

  record ByAssignedToTask(@Nonnull Specification<Task> taskSpecification)
      implements LabelSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification) implements LabelSpecification {}

  record BySpaceDbIdIn(@Nonnull Set<Long> spaceDbIds) implements LabelSpecification {}
}
