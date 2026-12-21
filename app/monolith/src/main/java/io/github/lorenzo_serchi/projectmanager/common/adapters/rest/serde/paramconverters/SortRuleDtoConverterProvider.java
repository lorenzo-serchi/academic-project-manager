/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.serde.paramconverters;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.ws.rs.ext.ParamConverter;
import jakarta.ws.rs.ext.ParamConverterProvider;
import jakarta.ws.rs.ext.Provider;
import java.lang.annotation.Annotation;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.Arrays;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;

@Provider
public class SortRuleDtoConverterProvider implements ParamConverterProvider {

  @Override
  public <T> ParamConverter<T> getConverter(
      Class<T> rawType, Type genericType, Annotation[] annotations) {
    if (SortRuleDto.class.isAssignableFrom(rawType)) {
      //noinspection unchecked
      final Class<? extends SortRuleDto> sortRuleClazz = (Class<? extends SortRuleDto>) rawType;

      // get components of the record
      if (!rawType.isRecord()) {
        return null;
      }
      final RecordComponent[] components = rawType.getRecordComponents();

      // get the type of the record's 'sort field' component
      final Class<? extends SortFieldDto> sortFieldClazz = getFirstSortFieldClazz(components);
      if (sortFieldClazz == null) {
        return null;
      }

      //noinspection unchecked
      return (ParamConverter<T>) new SortRuleDtoParamConverter(sortRuleClazz, sortFieldClazz);
    }
    return null;
  }

  // Safe: the types of the record components are filtered such that only those assignable from
  // SortFieldDto (i.e., subclasses/subinterfaces) are kept
  @SuppressWarnings("unchecked")
  private @Nullable Class<? extends SortFieldDto> getFirstSortFieldClazz(
      @Nonnull RecordComponent[] components) {
    return (Class<? extends SortFieldDto>)
        Arrays.stream(components)
            .map(RecordComponent::getType)
            .filter(SortFieldDto.class::isAssignableFrom)
            .findFirst()
            .orElse(null);
  }
}
