/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util;

import jakarta.annotation.Nonnull;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Objects;

/** Utility to keep generic type information at runtime (Super Type Token Pattern). */
public abstract class TypeRef<T> {
  private final Type type;

  protected TypeRef() {
    final Type superClass = getClass().getGenericSuperclass();
    if (!(superClass instanceof ParameterizedType p)) {
      throw new IllegalStateException("TypeRef must be created with actual type parameters.");
    }
    this.type = p.getActualTypeArguments()[0];
  }

  @Nonnull
  Type get() {
    return type;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(type);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TypeRef<?> typeRef)) return false;
    return Objects.equals(type, typeRef.type);
  }
}
