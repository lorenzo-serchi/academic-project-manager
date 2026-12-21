/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics;

import jakarta.annotation.Nonnull;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatistic.SpaceStatisticId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType.SpaceStatisticCategory;

public sealed interface SpaceStatisticSpecification extends LeafSpecification<SpaceStatistic> {

  static @Nonnull ByIdIn spaceStatisticIdIs(@Nonnull SpaceStatisticId id) {
    return new ByIdIn(Set.of(id));
  }

  static @Nonnull ByIdIn spaceStatisticIdIsIn(@Nonnull Set<SpaceStatisticId> ids) {
    return new ByIdIn(Set.copyOf(ids));
  }

  static @Nonnull ByTypeIn statisticCategoryIsIn(@Nonnull Set<SpaceStatisticCategory> categories) {
    return new ByTypeIn(
        categories.stream()
            .map(SpaceStatisticType::getTypesForCategory)
            .flatMap(Set::stream)
            .collect(Collectors.toSet()));
  }

  static @Nonnull ByTypeIn statisticTypeIs(@Nonnull SpaceStatisticType type) {
    return new ByTypeIn(Set.of(type));
  }

  static @Nonnull ByTypeIn statisticTypeIsIn(@Nonnull SpaceStatisticType... types) {
    return new ByTypeIn(Arrays.stream(types).collect(Collectors.toSet()));
  }

  static @Nonnull ByTypeIn statisticTypeIsIn(@Nonnull Set<SpaceStatisticType> types) {
    return new ByTypeIn(Set.copyOf(types));
  }

  static @Nonnull BySpace spaceIdOfStatisticIs(@Nonnull SpaceIdExt spaceId) {
    return new BySpace(SpaceSpecification.spaceIdIs(spaceId));
  }

  static @Nonnull BySpace spaceOfStatisticIs(@Nonnull Specification<Space> spaceSpecification) {
    return new BySpace(spaceSpecification);
  }

  static @Nonnull BySpaceDbIdIn spaceOfStatisticIs(@Nonnull Space space) {
    return new BySpaceDbIdIn(Set.of(space.getIdNonNull()));
  }

  record ByIdIn(@Nonnull Set<SpaceStatisticId> ids) implements SpaceStatisticSpecification {}

  record ByTypeIn(@Nonnull Set<SpaceStatisticType> types) implements SpaceStatisticSpecification {}

  record BySpace(@Nonnull Specification<Space> spaceSpecification)
      implements SpaceStatisticSpecification {}

  record BySpaceDbIdIn(@Nonnull Set<Long> spaceDbIds) implements SpaceStatisticSpecification {}
}
