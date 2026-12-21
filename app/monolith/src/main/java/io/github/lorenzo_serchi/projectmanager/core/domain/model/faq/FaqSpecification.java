/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.faq;

import jakarta.annotation.Nonnull;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public sealed interface FaqSpecification extends LeafSpecification<Faq> {

  static @Nonnull ByIdIn faqIdIs(@Nonnull FaqIdExt faqId) {
    return new ByIdIn(Set.of(faqId));
  }

  static @Nonnull ByIdIn faqIdIsIn(@Nonnull Set<FaqIdExt> faqIds) {
    return new ByIdIn(Set.copyOf(faqIds));
  }

  static @Nonnull ByDbIdIn faqIs(@Nonnull Faq faq) {
    return new ByDbIdIn(Set.of(faq.getIdNonNull()));
  }

  static @Nonnull ByTombstoned faqIsTombstoned() {
    return new ByTombstoned(true);
  }

  static @Nonnull ByTextSearch faqMatchesTextSearchQuery(@Nonnull String textSearchQuery) {
    return new ByTextSearch(textSearchQuery);
  }

  static @Nonnull ByDrafted faqDraftedStatusIs(boolean value) {
    return new ByDrafted(value);
  }

  static @Nonnull ByDrafted faqIsDrafted() {
    return new ByDrafted(true);
  }

  static @Nonnull ByDrafted faqIsNotDrafted() {
    return new ByDrafted(false);
  }

  static @Nonnull ByAssignedLabel faqHasLabelInHierarchyOfLabelWithIdIn(
      @Nonnull Set<LabelIdExt> labelIds) {
    return new ByAssignedLabel(LabelSpecification.labelIdIsIn(labelIds));
  }

  static @Nonnull BySpaceDbIdIn spaceOfFaqIs(@Nonnull Space space) {
    return new BySpaceDbIdIn(Set.of(space.getIdNonNull()));
  }

  static @Nonnull BySpace spaceOfFaqHasId(@Nonnull SpaceIdExt spaceId) {
    return new BySpace(SpaceSpecification.spaceIdIs(spaceId));
  }

  static @Nonnull BySpace userIsTheOrganizerOfTheSpaceOfTheFaq(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsOrganizerOfTheSpace(userId));
  }

  static @Nonnull BySpace userIsMemberOfTheSpaceOfTheFaq(@Nonnull UserIdExt userId) {
    return new BySpace(SpaceSpecification.userIsMemberOfTheSpace(userId));
  }

  record ByIdIn(@Nonnull Set<FaqIdExt> ids) implements FaqSpecification {}

  record ByDbIdIn(@Nonnull Set<Long> faqDbIds) implements FaqSpecification {}

  record ByTombstoned(boolean value) implements FaqSpecification {}

  record ByTextSearch(@Nonnull String value) implements FaqSpecification {}

  record ByDrafted(boolean value) implements FaqSpecification {}

  record ByAssignedLabel(@Nonnull Specification<Label> labelSpecification)
      implements FaqSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification) implements FaqSpecification {}

  record BySpaceDbIdIn(@Nonnull Set<Long> spaceDbIds) implements FaqSpecification {}
}
