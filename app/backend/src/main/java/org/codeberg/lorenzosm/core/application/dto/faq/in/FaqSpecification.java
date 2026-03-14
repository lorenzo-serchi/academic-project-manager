/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.faq.in;

import jakarta.annotation.Nonnull;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public sealed interface FaqSpecification extends LeafSpecification<Faq> {

  static @Nonnull ByFaqIdIn faqIdIs(@Nonnull FaqId faqId) {
    return new ByFaqIdIn(Set.of(faqId));
  }

  static @Nonnull ByFaqIdIn faqIdIsIn(@Nonnull Set<FaqId> faqIds) {
    return new ByFaqIdIn(faqIds);
  }

  static @Nonnull BySpaceIdIs spaceOfFaqHasId(@Nonnull SpaceId spaceId) {
    return new BySpaceIdIs(spaceId);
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

  static @Nonnull BySpaceWhereUserIsOrganizer userIsOrganizerOfTheSpaceOfTheFaq(
      @Nonnull UserId userId) {
    return new BySpaceWhereUserIsOrganizer(userId);
  }

  static @Nonnull BySpaceWhereUserIsMember userIsMemberOfTheSpaceOfTheFaq(@Nonnull UserId userId) {
    return new BySpaceWhereUserIsMember(userId);
  }

  record ByFaqIdIn(@Nonnull Set<FaqId> ids) implements FaqSpecification {}

  record BySpaceIdIs(@Nonnull SpaceId spaceId) implements FaqSpecification {}

  record ByDrafted(boolean value) implements FaqSpecification {}

  record BySpaceWhereUserIsOrganizer(@Nonnull UserId userId) implements FaqSpecification {}

  record BySpaceWhereUserIsMember(@Nonnull UserId userId) implements FaqSpecification {}
}
