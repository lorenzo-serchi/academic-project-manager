/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelColor;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelName;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FieldGenerator;

public final class LabelModel {

  // defaults
  private static final FieldGenerator<LabelName> DEFAULT_NAME =
      ctx -> {
        final String nameString =
            ctx.faker().number().digits(10)
                + "_"
                + ctx.faker().lebowski().character().replace(' ', '_');
        return LabelName.of(
            nameString.substring(0, Math.min(nameString.length(), LabelName.MAX_LENGTH)));
      };
  private static final FieldGenerator<LabelDescription> DEFAULT_DESCRIPTION =
      ctx -> {
        final String descriptionString = ctx.faker().lebowski().quote();
        return LabelDescription.of(
            descriptionString.substring(
                0, Math.min(descriptionString.length(), LabelDescription.MAX_LENGTH)));
      };
  private static final FieldGenerator<LabelColor> DEFAULT_COLOR =
      ctx ->
          LabelColor.ofRgb(
              String.format(
                  "#%02X%02X%02X",
                  ctx.faker().random().nextInt(0, 255),
                  ctx.faker().random().nextInt(0, 255),
                  ctx.faker().random().nextInt(0, 255)));

  private final FieldGenerator<LabelName> name;
  private final FieldGenerator<LabelDescription> description;
  private final FieldGenerator<LabelColor> color;

  private LabelModel(@Nonnull Builder builder) {
    name = Objects.requireNonNull(builder.name);
    description = Objects.requireNonNull(builder.description);
    color = Objects.requireNonNull(builder.color);
  }

  public static @Nonnull FieldGenerator<LabelName> getDefaultName() {
    return DEFAULT_NAME;
  }

  public static @Nonnull LabelModel ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull FieldGenerator<LabelName> name() {
    return name;
  }

  public @Nonnull FieldGenerator<LabelDescription> description() {
    return description;
  }

  public @Nonnull FieldGenerator<LabelColor> color() {
    return color;
  }

  public static final class Builder {

    private FieldGenerator<LabelName> name = DEFAULT_NAME;
    private FieldGenerator<LabelDescription> description = DEFAULT_DESCRIPTION;
    private FieldGenerator<LabelColor> color = DEFAULT_COLOR;

    private Builder() {}

    public Builder name(@Nonnull FieldGenerator<LabelName> name) {
      this.name = name;
      return this;
    }

    public Builder name(@Nonnull LabelName name) {
      this.name = ctx -> name;
      return this;
    }

    public Builder description(@Nonnull FieldGenerator<LabelDescription> description) {
      this.description = description;
      return this;
    }

    public Builder color(@Nonnull FieldGenerator<LabelColor> color) {
      this.color = color;
      return this;
    }

    public @Nonnull LabelModel build() {
      return new LabelModel(this);
    }
  }
}
