/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelColor;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;

public record LabelEntityDto(
    // non-optional fields
    long id,
    @Nonnull LabelIdExt labelId,
    @Nonnull LabelName name,
    @Nonnull LabelDescription description,
    @Nonnull Instant createdAt,
    @Nullable Instant modifiedAt,
    @Nonnull LabelColor color,
    @Nullable LabelIdExt parentLabelId,
    @Nonnull Byte childrenCount,
    // optional fields
    @Nullable CursoredPage<LabelEntityDto> children,
    @Nullable CursoredPage<LabelEntityDto> ancestors,
    @Nullable SpaceIdExt spaceId)
    implements EntityDto {

  private LabelEntityDto(@Nonnull Builder builder) {
    this(
        builder.id,
        builder.labelId,
        builder.name,
        builder.description,
        builder.createdAt,
        builder.modifiedAt,
        builder.color,
        builder.parentLabelId,
        builder.childrenCount,
        builder.children,
        builder.ancestors,
        builder.spaceId);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public static final class Builder {

    private long id;
    private LabelIdExt labelId;
    private LabelName name;
    private LabelDescription description;
    private Instant createdAt;
    private Instant modifiedAt;
    private LabelColor color;
    private LabelIdExt parentLabelId;
    private Byte childrenCount;
    private CursoredPage<LabelEntityDto> children;
    private CursoredPage<LabelEntityDto> ancestors;
    private SpaceIdExt spaceId;

    private Builder() {}

    public Builder id(long id) {
      this.id = id;
      return this;
    }

    public Builder labelId(@Nonnull LabelIdExt labelId) {
      this.labelId = labelId;
      return this;
    }

    public Builder name(@Nonnull LabelName name) {
      this.name = name;
      return this;
    }

    public Builder description(@Nonnull LabelDescription description) {
      this.description = description;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder modifiedAt(@Nullable Instant modifiedAt) {
      this.modifiedAt = modifiedAt;
      return this;
    }

    public Builder color(@Nonnull LabelColor color) {
      this.color = color;
      return this;
    }

    public Builder parentLabelId(@Nullable LabelIdExt parentLabelId) {
      this.parentLabelId = parentLabelId;
      return this;
    }

    public Builder childrenCount(byte childrenCount) {
      this.childrenCount = childrenCount;
      return this;
    }

    public Builder children(@Nullable CursoredPage<LabelEntityDto> children) {
      this.children = children;
      return this;
    }

    public Builder ancestors(@Nullable CursoredPage<LabelEntityDto> ancestors) {
      this.ancestors = ancestors;
      return this;
    }

    public Builder spaceId(@Nullable SpaceIdExt spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public LabelEntityDto build() {
      return new LabelEntityDto(this);
    }
  }
}
