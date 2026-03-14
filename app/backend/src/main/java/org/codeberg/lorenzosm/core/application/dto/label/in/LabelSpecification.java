/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.label.in;

import jakarta.annotation.Nonnull;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.label.LabelName;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public sealed interface LabelSpecification extends LeafSpecification<Label> {

  static @Nonnull BySpaceIdIs spaceOfTheLabelHasId(@Nonnull SpaceId spaceId) {
    return new BySpaceIdIs(spaceId);
  }

  static @Nonnull ByLabelIdIn labelIdIs(@Nonnull LabelId labelId) {
    return new ByLabelIdIn(Set.of(labelId));
  }

  static @Nonnull ByLabelIdIn labelIdIsIn(@Nonnull Set<LabelId> labelIds) {
    return new ByLabelIdIn(labelIds);
  }

  static @Nonnull ByName labelHasName(@Nonnull LabelName value) {
    return new ByName(value);
  }

  static @Nonnull ByHasParent labelHasParentStatus(boolean value) {
    return new ByHasParent(value);
  }

  static @Nonnull ByNameContains labelNameContains(@Nonnull String substring) {
    return new ByNameContains(substring);
  }

  static @Nonnull BySpaceWhereUserIsMember userIsMemberOfTheSpaceOfTheLabel(
      @Nonnull UserId userId) {
    return new BySpaceWhereUserIsMember(userId);
  }

  record BySpaceIdIs(@Nonnull SpaceId spaceId) implements LabelSpecification {}

  record ByLabelIdIn(@Nonnull Set<LabelId> ids) implements LabelSpecification {}

  record ByName(@Nonnull LabelName value) implements LabelSpecification {}

  record ByHasParent(boolean value) implements LabelSpecification {}

  record ByNameContains(@Nonnull String substring) implements LabelSpecification {}

  record BySpaceWhereUserIsMember(@Nonnull UserId userId) implements LabelSpecification {}
}
