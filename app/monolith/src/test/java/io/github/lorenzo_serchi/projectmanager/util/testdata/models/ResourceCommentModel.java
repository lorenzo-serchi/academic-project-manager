/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentText;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FieldGenerator;

public class ResourceCommentModel {

  // defaults
  private static final FieldGenerator<ResourceCommentText> DEFAULT_TEXT =
      ctx ->
          ResourceCommentText.of(
              ctx.faker().lorem().maxLengthSentence(ResourceCommentText.MAX_LENGTH));

  private final FieldGenerator<ResourceCommentText> text;

  private ResourceCommentModel(@Nonnull Builder builder) {
    text = Objects.requireNonNull(builder.text);
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static @Nonnull ResourceCommentModel ofDefault() {
    return newBuilder().build();
  }

  public @Nonnull FieldGenerator<ResourceCommentText> text() {
    return text;
  }

  public static final class Builder {

    private FieldGenerator<ResourceCommentText> text = DEFAULT_TEXT;

    private Builder() {}

    public Builder text(@Nonnull FieldGenerator<ResourceCommentText> text) {
      this.text = text;
      return this;
    }

    public @Nonnull ResourceCommentModel build() {
      return new ResourceCommentModel(this);
    }
  }
}
