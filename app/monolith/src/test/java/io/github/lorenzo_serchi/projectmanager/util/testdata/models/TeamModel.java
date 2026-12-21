/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FieldGenerator;

public final class TeamModel {

  // parameters
  private static final double DISCOVERABLE_PROBABILITY = 0.8;
  private static final double VERIFIED_PROBABILITY = 0.6;

  private static final FieldGenerator<Boolean> DEFAULT_DISCOVERABLE =
      ctx -> ctx.sampleBernoulli(DISCOVERABLE_PROBABILITY);
  private static final FieldGenerator<Boolean> DEFAULT_VERIFIED =
      ctx -> ctx.sampleBernoulli(VERIFIED_PROBABILITY);

  private final FieldGenerator<Boolean> discoverable;
  private final FieldGenerator<Boolean> verified;

  private TeamModel(@Nonnull Builder builder) {
    discoverable = Objects.requireNonNull(builder.discoverable);
    verified = Objects.requireNonNull(builder.verified);
  }

  public static @Nonnull TeamModel ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull TeamModel ofDiscoverable() {
    return newBuilder().discoverable(true).build();
  }

  public static @Nonnull TeamModel ofJoinable() {
    return newBuilder().discoverable(true).verified(false).build();
  }

  public static @Nonnull TeamModel ofHidden() {
    return newBuilder().discoverable(false).build();
  }

  public static @Nonnull TeamModel ofVerified() {
    return newBuilder().verified(true).build();
  }

  public static @Nonnull TeamModel ofUnverified() {
    return newBuilder().verified(false).build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull FieldGenerator<Boolean> discoverable() {
    return discoverable;
  }

  public @Nonnull FieldGenerator<Boolean> verified() {
    return verified;
  }

  public static final class Builder {

    private FieldGenerator<Boolean> discoverable = DEFAULT_DISCOVERABLE;
    private FieldGenerator<Boolean> verified = DEFAULT_VERIFIED;

    private Builder() {}

    public Builder discoverable(@Nonnull FieldGenerator<Boolean> discoverable) {
      this.discoverable = discoverable;
      return this;
    }

    public Builder discoverable(boolean discoverable) {
      this.discoverable = ctx -> discoverable;
      return this;
    }

    public Builder verified(@Nonnull FieldGenerator<Boolean> verified) {
      this.verified = verified;
      return this;
    }

    public Builder verified(boolean verified) {
      this.verified = ctx -> verified;
      return this;
    }

    public @Nonnull TeamModel build() {
      return new TeamModel(this);
    }
  }
}
