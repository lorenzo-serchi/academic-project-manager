/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.FieldGenerator;

public final class TeamModel {

  // parameters
  private static final double CREATOR_PUBLISHING_CONSENT_PROBABILITY = 0.8;
  private static final double DISCOVERABLE_PROBABILITY = 0.8;

  private static final FieldGenerator<Boolean> DEFAULT_CREATOR_PUBLISHING_CONSENT =
      ctx -> ctx.sampleBernoulli(CREATOR_PUBLISHING_CONSENT_PROBABILITY);
  private static final FieldGenerator<Boolean> DEFAULT_DISCOVERABLE =
      ctx -> ctx.sampleBernoulli(DISCOVERABLE_PROBABILITY);

  private final FieldGenerator<Boolean> creatorPublishingConsent;
  private final FieldGenerator<Boolean> discoverable;

  private TeamModel(@Nonnull Builder builder) {
    creatorPublishingConsent = Objects.requireNonNull(builder.creatorPublishingConsent);
    discoverable = Objects.requireNonNull(builder.discoverable);
  }

  public static @Nonnull TeamModel ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull FieldGenerator<Boolean> discoverable() {
    return discoverable;
  }

  public @Nonnull FieldGenerator<Boolean> creatorPublishingConsent() {
    return creatorPublishingConsent;
  }

  public static final class Builder {

    private FieldGenerator<Boolean> creatorPublishingConsent = DEFAULT_CREATOR_PUBLISHING_CONSENT;
    private FieldGenerator<Boolean> discoverable = DEFAULT_DISCOVERABLE;

    private Builder() {}

    public Builder creatorPublishingConsent(
        @Nonnull FieldGenerator<Boolean> creatorPublishingConsent) {
      this.creatorPublishingConsent = creatorPublishingConsent;
      return this;
    }

    public Builder discoverable(@Nonnull FieldGenerator<Boolean> discoverable) {
      this.discoverable = discoverable;
      return this;
    }

    public @Nonnull TeamModel build() {
      return new TeamModel(this);
    }
  }
}
