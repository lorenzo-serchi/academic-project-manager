/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.label.in;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.label.LabelColor;
import org.codeberg.lorenzosm.core.domain.model.label.LabelDescription;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.label.LabelName;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;

public final class CreateLabelCommand {

  private final SpaceId spaceId;
  private final LabelName name;
  private final LabelDescription description;
  private final LabelColor color;
  private final LabelId parentLabelId;

  private CreateLabelCommand(@Nonnull Builder builder) {
    spaceId = Objects.requireNonNull(builder.spaceId);
    name = Objects.requireNonNull(builder.name);
    description = Objects.requireNonNull(builder.description);
    color = builder.color;
    parentLabelId = builder.parentLabelId;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull SpaceId spaceId() {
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

  public @Nullable LabelId parentLabelId() {
    return parentLabelId;
  }

  public static final class Builder {

    private SpaceId spaceId;
    private LabelName name;
    private LabelDescription description;
    private LabelColor color;
    private LabelId parentLabelId;

    private Builder() {}

    public Builder spaceId(@Nonnull SpaceId spaceId) {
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

    public Builder parentLabelId(@Nullable LabelId parentLabelId) {
      this.parentLabelId = parentLabelId;
      return this;
    }

    public CreateLabelCommand build() {
      return new CreateLabelCommand(this);
    }
  }
}
