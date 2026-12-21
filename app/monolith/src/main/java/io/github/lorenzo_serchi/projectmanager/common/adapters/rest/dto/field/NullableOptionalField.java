/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Function;

/**
 * When paired with {@link JsonInclude @JsonInclude} and the {@link Include#NON_NULL
 * Include.NON_NULL} inclusion rule, this wrapper enables optional inclusion of fields in DTOs. .
 *
 * @see NonNullableOptionalField
 */
public class NullableOptionalField<T> {

  private static final NullableOptionalField<?> EMPTY = NullableOptionalField.of(null);

  private final T value;

  private NullableOptionalField(@Nullable T value) {
    this.value = value;
  }

  public static <T> @Nonnull NullableOptionalField<T> of(@Nullable T value) {
    return new NullableOptionalField<>(value);
  }

  @SuppressWarnings("unchecked")
  private static <T> @Nonnull NullableOptionalField<T> empty() {
    return (NullableOptionalField<T>) EMPTY;
  }

  @JsonValue
  public @Nullable T get() {
    return value;
  }

  /**
   * If a value is present, returns the value, otherwise throws {@code NoSuchElementException}.
   *
   * @throws NoSuchElementException if no value is present
   */
  public @Nonnull T getNonNull() {
    if (value == null) {
      throw new NoSuchElementException("No value present");
    }
    return value;
  }

  /**
   * If a value is present, returns a {@code NullableOptionalField} set with the result of applying
   * the provided {@code mapper} to the value, otherwise returns an empty {@code
   * NullableOptionalField}.
   */
  public <U> @Nonnull NullableOptionalField<U> map(
      @Nonnull Function<? super T, ? extends U> mapper) {
    Objects.requireNonNull(mapper);
    if (value == null) {
      return empty();
    } else {
      return NullableOptionalField.of(mapper.apply(value));
    }
  }
}
