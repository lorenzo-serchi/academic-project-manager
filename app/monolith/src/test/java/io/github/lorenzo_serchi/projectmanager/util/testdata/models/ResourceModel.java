/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.nio.charset.StandardCharsets;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceData;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FieldGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.NullableFieldGenerator;

public class ResourceModel {

  // parameters
  private static final double FOLDER_PROBABILITY = 0.2;

  // defaults
  private static final FieldGenerator<ResourceName> DEFAULT_NAME =
      ctx -> {
        final String nameString =
            ctx.faker().number().digits(10)
                + "_"
                + ctx.faker().file().fileName("", null, null, "").replace(' ', '_');
        return ResourceName.of(
            nameString.substring(0, Math.min(nameString.length(), ResourceName.MAX_LENGTH)));
      };
  private static final FieldGenerator<ResourceData> DEFAULT_DATA =
      ctx ->
          ResourceData.of(
              ctx.faker().lorem().maxLengthSentence(100).getBytes(StandardCharsets.UTF_8),
              ctx.faker().file().mimeType());
  private final FieldGenerator<ResourceName> name;
  private final NullableFieldGenerator<ResourceData> data;
  private ResourceModel(@Nonnull Builder builder) {
    name = builder.name;
    data = builder.data;
  }

  public static @Nonnull FieldGenerator<ResourceName> getDefaultName() {
    return DEFAULT_NAME;
  }

  public static @Nonnull ResourceModel ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull ResourceModel ofFolder() {
    return newBuilder().data((ResourceData) null).build();
  }

  public static @Nonnull ResourceModel ofFile() {
    return newBuilder().data(DEFAULT_DATA::generate).build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull FieldGenerator<ResourceName> name() {
    return name;
  }

  public @Nonnull NullableFieldGenerator<ResourceData> data() {
    return data;
  }

  public static final class Builder {

    private FieldGenerator<ResourceName> name = DEFAULT_NAME;
    private NullableFieldGenerator<ResourceData> data =
        ctx -> ctx.sampleBernoulli(FOLDER_PROBABILITY) ? null : DEFAULT_DATA.generate(ctx);

    private Builder() {}

    public Builder name(@Nonnull FieldGenerator<ResourceName> name) {
      this.name = name;
      return this;
    }

    public Builder name(@Nonnull ResourceName name) {
      this.name = ctx -> name;
      return this;
    }

    public Builder data(@Nonnull NullableFieldGenerator<ResourceData> data) {
      this.data = data;
      return this;
    }

    public Builder data(@Nullable ResourceData data) {
      this.data = ctx -> data;
      return this;
    }

    public @Nonnull ResourceModel build() {
      return new ResourceModel(this);
    }
  }
}
