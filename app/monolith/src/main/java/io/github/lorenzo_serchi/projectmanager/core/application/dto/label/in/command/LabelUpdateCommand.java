/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelColor;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelName;

public class LabelUpdateCommand {

  private final LabelIdExt labelId;
  private final NonNullableUpdate<LabelName> name;
  private final NonNullableUpdate<LabelDescription> description;
  private final NonNullableUpdate<LabelColor> color;

  private LabelUpdateCommand(@Nonnull Builder builder) {
    labelId = Objects.requireNonNull(builder.labelId);
    name = builder.name;
    description = builder.description;
    color = builder.color;
  }

  public static Builder newBuilder(@Nonnull LabelIdExt labelId) {
    return new Builder(labelId);
  }

  public @Nonnull LabelIdExt labelId() {
    return labelId;
  }

  public @Nullable NonNullableUpdate<LabelName> name() {
    return name;
  }

  public @Nullable NonNullableUpdate<LabelDescription> description() {
    return description;
  }

  public @Nullable NonNullableUpdate<LabelColor> color() {
    return color;
  }

  public static final class Builder {

    private final LabelIdExt labelId;
    private NonNullableUpdate<LabelName> name;
    private NonNullableUpdate<LabelDescription> description;
    private NonNullableUpdate<LabelColor> color;

    private Builder(@Nonnull LabelIdExt labelId) {
      this.labelId = labelId;
    }

    public Builder name(@Nonnull LabelName name) {
      this.name = NonNullableUpdate.of(name);
      return this;
    }

    public Builder description(@Nonnull LabelDescription description) {
      this.description = NonNullableUpdate.of(description);
      return this;
    }

    public Builder color(@Nonnull LabelColor color) {
      this.color = NonNullableUpdate.of(color);
      return this;
    }

    public LabelUpdateCommand build() {
      return new LabelUpdateCommand(this);
    }
  }
}
