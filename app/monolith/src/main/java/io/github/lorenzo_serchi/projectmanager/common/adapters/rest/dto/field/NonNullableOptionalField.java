/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.function.Function;

/**
 * When paired with {@link JsonInclude @JsonInclude} and the {@link Include#NON_NULL
 * Include.NON_NULL} inclusion rule, this wrapper enables optional inclusion of fields in DTOs. .
 *
 * @see NullableOptionalField
 */
public class NonNullableOptionalField<T> {

  private final @NotNull T value;

  private NonNullableOptionalField(@Nonnull T value) {
    this.value = Objects.requireNonNull(value);
  }

  public static <T> @Nonnull NonNullableOptionalField<T> of(@Nonnull T value) {
    return new NonNullableOptionalField<>(value);
  }

  public <U> @Nonnull NonNullableOptionalField<U> map(
      @Nonnull Function<? super T, ? extends U> mapper) {
    Objects.requireNonNull(mapper);
    return NonNullableOptionalField.of(mapper.apply(value));
  }

  @JsonValue
  public @Nonnull T get() {
    return value;
  }
}
