/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.dto.out;

import static java.util.Collections.emptyList;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "CursoredPage",
    description = "Page of data. Enables fetching more via cursor-based pagination.")
@JsonDeserialize(builder = CursoredPageDto.Builder.class)
public class CursoredPageDto<D> implements ApplicationDto {

  @Schema(description = "Data of the page.", readOnly = true)
  private @NotNull List<D> data;

  @Schema(description = "Count of the number of elements in the page.", readOnly = true)
  private int count;

  @Schema(description = "Cursor to fetch the previous page.", readOnly = true)
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private String prevCursor;

  @Schema(description = "Cursor to fetch the next page.", readOnly = true)
  @JsonInclude(JsonInclude.Include.NON_NULL)
  private String nextCursor;

  private CursoredPageDto(Builder<D> builder) {
    data = List.copyOf(builder.data);
    count = data.size();
    prevCursor = builder.prevCursor;
    nextCursor = builder.nextCursor;
  }

  // used for OpenAPI schema (fields cannot be final)
  protected CursoredPageDto() {}

  public static <D> Builder<D> newBuilder() {
    return new Builder<>();
  }

  public static <D> CursoredPageDto<D> emptyPage() {
    return new Builder<D>().build();
  }

  public @Nonnull List<D> getData() {
    return data;
  }

  public int getCount() {
    return count;
  }

  public @Nullable String getPrevCursor() {
    return prevCursor;
  }

  public @Nullable String getNextCursor() {
    return nextCursor;
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder<D1> {

    private List<D1> data = emptyList();
    private String prevCursor;
    private String nextCursor;

    private Builder() {}

    public Builder<D1> data(@Nonnull List<D1> data) {
      this.data = data;
      return this;
    }

    public Builder<D1> prevCursor(@Nullable String prevCursor) {
      this.prevCursor = prevCursor;
      return this;
    }

    public Builder<D1> nextCursor(@Nullable String nextCursor) {
      this.nextCursor = nextCursor;
      return this;
    }

    public CursoredPageDto<D1> build() {
      return new CursoredPageDto<>(this);
    }
  }
}
