/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelColor;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;

public final class LabelCreationCommand {

  private final SpaceIdExt spaceId;
  private final LabelName name;
  private final LabelDescription description;
  private final LabelColor color;
  private final LabelIdExt parentLabelId;

  private LabelCreationCommand(@Nonnull Builder builder) {
    spaceId = Objects.requireNonNull(builder.spaceId);
    name = Objects.requireNonNull(builder.name);
    description = Objects.requireNonNull(builder.description);
    color = builder.color;
    parentLabelId = builder.parentLabelId;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull SpaceIdExt spaceId() {
    return spaceId;
  }

  public @Nonnull LabelName name() {
    return name;
  }

  public @Nonnull LabelDescription description() {
    return description;
  }

  public @Nullable LabelColor color() {
    return color;
  }

  public @Nullable LabelIdExt parentLabelId() {
    return parentLabelId;
  }

  public static final class Builder {

    private SpaceIdExt spaceId;
    private LabelName name;
    private LabelDescription description;
    private LabelColor color;
    private LabelIdExt parentLabelId;

    private Builder() {}

    public Builder spaceId(@Nonnull SpaceIdExt spaceId) {
      this.spaceId = spaceId;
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

    public Builder color(@Nullable LabelColor color) {
      this.color = color;
      return this;
    }

    public Builder parentLabelId(@Nullable LabelIdExt parentLabelId) {
      this.parentLabelId = parentLabelId;
      return this;
    }

    public LabelCreationCommand build() {
      return new LabelCreationCommand(this);
    }
  }
}
