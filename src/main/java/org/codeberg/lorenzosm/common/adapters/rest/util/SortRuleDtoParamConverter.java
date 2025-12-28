/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.util;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ext.ParamConverter;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortRuleDto;

class SortRuleDtoParamConverter implements ParamConverter<SortRuleDto> {

  private final Class<? extends SortRuleDto> sortRuleClazz;
  private final Class<? extends SortFieldDto> sortFieldClazz;

  SortRuleDtoParamConverter(
      @Nonnull Class<? extends SortRuleDto> sortRuleClazz,
      @Nonnull Class<? extends SortFieldDto> sortFieldClazz) {
    this.sortRuleClazz = sortRuleClazz;
    this.sortFieldClazz = sortFieldClazz;
  }

  @Override
  public SortRuleDto fromString(String value) {
    // normalize and extract two values separated by ':'
    if (value == null || value.isBlank()) {
      return null;
    }
    final String[] values = value.trim().toUpperCase().split(":");
    if (values.length != 2) {
      throw new BadRequestException();
    }

    // parse the 'sort field' value as an enum
    final Object sortFieldValue = getMatchingEnum(values[0], sortFieldClazz);
    if (sortFieldValue == null) {
      throw new BadRequestException(); // TODO: return a better message to client
    }

    // parse the 'sort direction' value as an enum
    final SortDirectionDto sortDirectionValue =
        getMatchingEnum(values[1], SortDirectionDto.class);
    if (sortDirectionValue == null) {
      throw new BadRequestException(); // TODO: return a better message to client
    }

    // create the record with the parsed values
    return createInstance(sortRuleClazz, sortFieldClazz.cast(sortFieldValue), sortDirectionValue);
  }

  @Override
  public String toString(SortRuleDto value) {
    if (value == null) {
      return null;
    }
    return value.sortField().name() + ":" + value.sortDirection().name();
  }

  private <T> @Nullable T getMatchingEnum(@Nonnull String value, @Nonnull Class<T> clazz) {
    if (!clazz.isEnum()) {
      return null;
    }
    return
        Arrays.stream(clazz.getEnumConstants())
            .filter(e -> ((Enum<?>) e).name().equals(value))
            .findAny()
            .orElse(null);
  }

  private <T> @Nullable T createInstance(
      @Nonnull Class<T> rawType,
      @Nonnull SortFieldDto sortField,
      @Nonnull SortDirectionDto sortDirection) {
    try {
      // attempt to use the first permutation of arguments
      return rawType
          .getDeclaredConstructor(sortField.getClass(), SortDirectionDto.class)
          .newInstance(sortField, sortDirection);
    } catch (NoSuchMethodException e) {
      try {
        // attempt the second permutation
        return rawType
            .getDeclaredConstructor(SortDirectionDto.class, sortField.getClass())
            .newInstance(sortDirection, sortField);
      } catch (NoSuchMethodException
               | InvocationTargetException
               | InstantiationException
               | IllegalAccessException ex) {
        return null;
      }
    } catch (InvocationTargetException
             | InstantiationException
             | IllegalAccessException ex) {
      return null;
    }
  }
}
