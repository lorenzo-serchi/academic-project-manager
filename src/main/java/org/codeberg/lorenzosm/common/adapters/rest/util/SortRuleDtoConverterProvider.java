 /*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.util;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.ext.ParamConverter;
import jakarta.ws.rs.ext.ParamConverterProvider;
import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Optional;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortDirectionDto;
import org.codeberg.lorenzosm.common.adapters.rest.dto.SortFieldDto;

// FIXME: this throws an exception with resteasy reactive (Quarkus rest)
//@Provider
public class SortRuleDtoConverterProvider implements ParamConverterProvider {

  @Override
  public <T> ParamConverter<T> getConverter(
      Class<T> rawType, Type genericType, Annotation[] annotations) {

    // get components of the record
    if (!rawType.isRecord()) {
      return null;
    }
    final RecordComponent[] components = rawType.getRecordComponents();

    // get the record's 'sort field' component
    final SortFieldDto sortField = getFirstMatchingType(components, SortFieldDto.class);
    if (sortField == null) {
      return null;
    }

    // get the record's 'sort direction' component
    final SortDirectionDto sortDirection = getFirstMatchingType(components, SortDirectionDto.class);
    if (sortDirection == null) {
      return null;
    }

    // map the parameter's value to the components
    return new ParamConverter<T>() {
      @Override
      public T fromString(String value) {
        // normalize and extract two values separated by ':'
        if (value == null || value.isBlank()) {
          return null;
        }
        final String[] values = value.trim().toUpperCase().split(":");
        if (values.length != 2) {
          throw new BadRequestException();
        }

        // parse the 'sort field' value as an enum
        final Class<? extends SortFieldDto> sortFieldType = sortField.getClass();
        final Object sortFieldValue = getMatchingEnum(values[0], sortFieldType);
        if (sortFieldValue == null) {
          return null;
        }

        // parse the 'sort direction' value as an enum
        final SortDirectionDto sortDirectionValue =
            getMatchingEnum(values[1], SortDirectionDto.class);
        if (sortDirectionValue == null) {
          return null;
        }

        // create the record with the parsed values
        return createInstance(rawType, sortFieldType.cast(sortFieldValue), sortDirectionValue);
      }

      @Override
      public String toString(T value) {
        if (value == null) {
          return null;
        }
        return sortField.name() + ":" + sortDirection.name();
      }
    };
  }

  private <T> @Nullable T getFirstMatchingType(
      @Nonnull RecordComponent[] components, @Nonnull Class<T> clazz) {
    final Optional<RecordComponent> match =
        Arrays.stream(components).filter(rc -> clazz.isAssignableFrom(rc.getClass())).findFirst();
    if (match.isPresent()) {
      return clazz.cast(match);
    } else {
      return null;
    }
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
