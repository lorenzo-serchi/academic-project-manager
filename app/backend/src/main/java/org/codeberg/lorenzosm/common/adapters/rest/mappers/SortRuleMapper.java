/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.mappers;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.FieldSortRule;
import org.codeberg.lorenzosm.common.application.dto.in.SortRule.SortDirection;
import org.codeberg.lorenzosm.common.application.dto.in.SortRules;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;

@Dependent
public class SortRuleMapper {

  public <E extends AbstractBaseEntity, F extends SortFieldDto> @Nullable SortRules<E> toDomain(
      @Nonnull List<? extends SortRuleDto> rawSortRuleDtos,
      @Nonnull Class<F> sortFieldDtoType,
      @Nonnull BiFunction<F, SortDirection, FieldSortRule<E>> mapper) {
    if (rawSortRuleDtos.isEmpty()) {
      return null;
    }

    rawSortRuleDtos.removeIf(Objects::isNull);

    final List<SortRuleDto> sortRuleDtos = toNormalizedSortRules(rawSortRuleDtos);

    final var sortRules = SortRules.<E>newBuilder();
    for (SortRuleDto sortRuleDto : sortRuleDtos) {
      final SortDirection sortDirection = toDomain(sortRuleDto.sortDirection());
      // FIXME: this is not a safe cast
      final SortRule<E> nextSortRule =
          mapper.apply(sortFieldDtoType.cast(sortRuleDto.sortField()), sortDirection);
      sortRules.rule(nextSortRule);
    }

    return sortRules.build();
  }

  private @Nonnull SortDirection toDomain(@Nonnull SortDirectionDto sortDirectionDto) {
    return switch (sortDirectionDto) {
      case ASC -> SortDirection.ASC;
      case DESC -> SortDirection.DESC;
    };
  }

  /** Normalizes the sort rules by selecting only the latest occurrence for a given sort field. */
  private @Nonnull List<SortRuleDto> toNormalizedSortRules(
      @Nonnull List<? extends SortRuleDto> rawSortRules) {
    final LinkedHashMap<SortFieldDto, SortRuleDto> sortRulesInvertedOrder = new LinkedHashMap<>();
    for (SortRuleDto rawSortRule : rawSortRules.reversed()) {
      sortRulesInvertedOrder.putIfAbsent(rawSortRule.sortField(), rawSortRule);
    }
    return new ArrayList<>(sortRulesInvertedOrder.values()).reversed();
  }
}
