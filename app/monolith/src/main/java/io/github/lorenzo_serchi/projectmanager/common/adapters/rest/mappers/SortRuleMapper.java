/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers;

import static java.util.Collections.emptyList;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.SortRule.SortDirection;

@Dependent
public class SortRuleMapper {

  public <S extends SortRuleDto<F>, F extends SortFieldDto, R extends SortRule>
      @Nonnull List<R> toDomain(
          @Nonnull List<S> rawSortRuleDtos, @Nonnull BiFunction<F, SortDirection, R> mapper) {
    if (rawSortRuleDtos.isEmpty()) {
      return emptyList();
    }
    rawSortRuleDtos.removeIf(Objects::isNull);
    final List<S> sortRuleDtos = toNormalizedSortRules(rawSortRuleDtos);

    final List<R> sortRules = new ArrayList<>();
    for (S sortRuleDto : sortRuleDtos) {
      sortRules.add(doToDomain(sortRuleDto, mapper));
    }
    return sortRules;
  }

  public <S extends SortRuleDto<F>, F extends SortFieldDto, R extends SortRule> @Nonnull R toDomain(
      @Nonnull S sortRuleDto, @Nonnull BiFunction<F, SortDirection, R> mapper) {
    return doToDomain(sortRuleDto, mapper);
  }

  private <S extends SortRuleDto<F>, F extends SortFieldDto, R extends SortRule>
      @Nonnull R doToDomain(
          @Nonnull S sortRuleDto, @Nonnull BiFunction<F, SortDirection, R> mapper) {
    final SortDirection sortDirection = toDomain(sortRuleDto.sortDirection());
    return mapper.apply(sortRuleDto.sortField(), sortDirection);
  }

  private @Nonnull SortDirection toDomain(@Nonnull SortDirectionDto sortDirectionDto) {
    return switch (sortDirectionDto) {
      case ASC -> SortDirection.ASC;
      case DESC -> SortDirection.DESC;
    };
  }

  /** Normalizes the sort rules by selecting only the latest occurrence for a given sort field. */
  private <S extends SortRuleDto<F>, F extends SortFieldDto> @Nonnull List<S> toNormalizedSortRules(
      @Nonnull List<S> sortRules) {
    final LinkedHashMap<SortFieldDto, S> normalizedSortRules = new LinkedHashMap<>();
    for (S sortRule : sortRules.reversed()) {
      normalizedSortRules.putIfAbsent(sortRule.sortField(), sortRule);
    }
    return new ArrayList<>(normalizedSortRules.values()).reversed();
  }
}
