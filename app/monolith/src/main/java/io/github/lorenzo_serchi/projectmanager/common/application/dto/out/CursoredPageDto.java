/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.dto.out;

import static java.util.Collections.emptyList;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "CursoredPage",
    description = "Page of data. Enables fetching more via cursor-based pagination.")
public class CursoredPageDto<D> implements ApplicationDto {

  public static final String ITEMS_KEY = "items";
  public static final String COUNT_KEY = "count";
  public static final String NEXT_CURSOR_KEY = "nextCursor";

  @Schema(description = "Items in the page.", readOnly = true)
  @JsonProperty(ITEMS_KEY)
  private @NotNull List<D> items;

  @Schema(description = "Count of the number of elements in the page.", readOnly = true)
  @JsonProperty(COUNT_KEY)
  private int count;

  @Schema(description = "Cursor to fetch the next page.", readOnly = true)
  @JsonProperty(NEXT_CURSOR_KEY)
  @JsonInclude(Include.NON_NULL)
  private String nextCursor;

  private CursoredPageDto(@Nonnull Builder<D> builder) {
    items = List.copyOf(builder.items);
    count = items.size();
    nextCursor = builder.nextCursor;
  }

  protected CursoredPageDto() {}

  public static <D> @Nonnull Builder<D> newBuilder() {
    return new Builder<>();
  }

  public static <D> @Nonnull CursoredPageDto<D> emptyPage() {
    return new Builder<D>().build();
  }

  public static <D1, D2> @Nonnull CursoredPageDto<D1> mappingFrom(
      @Nonnull CursoredPageDto<D2> other, @Nonnull Function<D2, D1> itemMapper) {
    return new CursoredPageDto.Builder<D1>()
        .items(other.items.stream().map(itemMapper).toList())
        .nextCursor(other.nextCursor)
        .build();
  }

  public @Nonnull Stream<D> stream() {
    return items.stream();
  }

  public @Nonnull List<D> items() {
    return items;
  }

  public int count() {
    return count;
  }

  public static final class Builder<D1> {
    private List<D1> items = emptyList();
    private String nextCursor;

    private Builder() {}

    public Builder<D1> items(@Nonnull List<D1> items) {
      this.items = items;
      return this;
    }

    public Builder<D1> nextCursor(@Nullable String nextCursor) {
      this.nextCursor = nextCursor;
      return this;
    }

    public @Nonnull CursoredPageDto<D1> build() {
      return new CursoredPageDto<>(this);
    }
  }
}
