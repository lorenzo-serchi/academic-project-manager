/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.serde.paramconverters;

import jakarta.ws.rs.ext.ParamConverter;
import jakarta.ws.rs.ext.ParamConverterProvider;
import jakarta.ws.rs.ext.Provider;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;

@Provider
public class CaseInsensitiveEnumConverterProvider implements ParamConverterProvider {

  @Override
  public <T> ParamConverter<T> getConverter(
      Class<T> rawType, Type genericType, Annotation[] annotations) {
    if (!rawType.isEnum()) return null;
    return new ParamConverter<T>() {
      @Override
      public T fromString(String value) {
        if (value == null) return null;
        for (T c : rawType.getEnumConstants()) {
          if (((Enum<?>) c).name().equalsIgnoreCase(value)) {
            return c;
          }
        }
        return null;
      }

      @Override
      public String toString(T value) {
        return value.toString().toLowerCase();
      }
    };
  }
}
