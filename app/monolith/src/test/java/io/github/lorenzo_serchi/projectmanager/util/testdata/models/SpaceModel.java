/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.util.MathUtil;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpacePreferences;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FieldGenerator;

public final class SpaceModel {

  // parameters
  private static final double LOCKED_PROBABILITY = 0.1;
  private static final double DISCOVERABLE_PROBABILITY = 0.8;
  private static final double ALLOW_TASK_PROPOSAL_PROBABILITY = 0.95;

  // defaults
  private static final FieldGenerator<SpaceName> DEFAULT_NAME =
      ctx -> {
        final String nameString =
            "[" + ctx.faker().number().digits(10) + "] " + ctx.faker().educator().course();
        return SpaceName.of(
            nameString.substring(0, Math.min(nameString.length(), SpaceName.MAX_LENGTH)));
      };
  private static final FieldGenerator<SpaceDescription> DEFAULT_DESCRIPTION =
      ctx ->
          SpaceDescription.of(ctx.faker().lorem().maxLengthSentence(SpaceDescription.MAX_LENGTH));
  private static final FieldGenerator<Boolean> DEFAULT_LOCKED =
      ctx -> ctx.sampleBernoulli(LOCKED_PROBABILITY);
  private static final FieldGenerator<Boolean> DEFAULT_DISCOVERABLE =
      ctx -> ctx.sampleBernoulli(DISCOVERABLE_PROBABILITY);
  private static final FieldGenerator<String> DEFAULT_CANDIDATE_PASSWORD =
      ctx -> ctx.faker().credentials().password();
  private static final FieldGenerator<String> DEFAULT_ADVISOR_PASSWORD =
      ctx -> ctx.faker().credentials().password();
  private static final FieldGenerator<SpacePreferences> DEFAULT_PREFERENCES =
      ctx ->
          SpacePreferences.newBuilder()
              .allowTaskProposal(ctx.sampleBernoulli(ALLOW_TASK_PROPOSAL_PROBABILITY))
              .teamMembershipsLimit(
                  MathUtil.toByteExact(ctx.faker().number().numberBetween(1, Byte.MAX_VALUE)))
              .build();

  private final FieldGenerator<SpaceName> name;
  private final FieldGenerator<SpaceDescription> description;
  private final FieldGenerator<Boolean> locked;
  private final FieldGenerator<Boolean> discoverable;
  private final FieldGenerator<String> candidatePassword;
  private final FieldGenerator<String> advisorPassword;
  private final FieldGenerator<SpacePreferences> preferences;

  private SpaceModel(@Nonnull Builder builder) {
    name = Objects.requireNonNull(builder.name);
    description = Objects.requireNonNull(builder.description);
    locked = Objects.requireNonNull(builder.locked);
    discoverable = Objects.requireNonNull(builder.discoverable);
    candidatePassword = Objects.requireNonNull(builder.candidatePassword);
    advisorPassword = Objects.requireNonNull(builder.advisorPassword);
    preferences = Objects.requireNonNull(builder.preferences);
  }

  public static @Nonnull SpaceModel ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull SpaceModel ofJoinable() {
    return SpaceModel.newBuilder().discoverable(true).locked(false).build();
  }

  public static @Nonnull Builder newJoinableSpace() {
    return SpaceModel.newBuilder().discoverable(true).locked(false);
  }

  public static @Nonnull SpaceModel ofLocked() {
    return newBuilder().locked(ctx -> true).build();
  }

  public static @Nonnull SpaceModel ofUnlocked() {
    return newBuilder().locked(ctx -> false).build();
  }

  public static @Nonnull SpaceModel ofHidden() {
    return newBuilder().discoverable(ctx -> false).build();
  }

  public static @Nonnull SpaceModel ofDiscoverable() {
    return newBuilder().discoverable(ctx -> true).build();
  }

  public static @Nonnull FieldGenerator<SpaceName> getDefaultName() {
    return DEFAULT_NAME;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull FieldGenerator<SpaceName> name() {
    return name;
  }

  public @Nonnull FieldGenerator<SpaceDescription> description() {
    return description;
  }

  public @Nonnull FieldGenerator<Boolean> locked() {
    return locked;
  }

  public @Nonnull FieldGenerator<Boolean> discoverable() {
    return discoverable;
  }

  public @Nonnull FieldGenerator<String> candidatePassword() {
    return candidatePassword;
  }

  public @Nonnull FieldGenerator<String> advisorPassword() {
    return advisorPassword;
  }

  public @Nonnull FieldGenerator<SpacePreferences> preferences() {
    return preferences;
  }

  public static final class Builder {

    private FieldGenerator<SpaceName> name = DEFAULT_NAME;
    private FieldGenerator<SpaceDescription> description = DEFAULT_DESCRIPTION;
    private FieldGenerator<Boolean> locked = DEFAULT_LOCKED;
    private FieldGenerator<Boolean> discoverable = DEFAULT_DISCOVERABLE;
    private FieldGenerator<String> candidatePassword = DEFAULT_CANDIDATE_PASSWORD;
    private FieldGenerator<String> advisorPassword = DEFAULT_ADVISOR_PASSWORD;
    private FieldGenerator<SpacePreferences> preferences = DEFAULT_PREFERENCES;

    private Builder() {}

    public Builder name(@Nonnull FieldGenerator<SpaceName> name) {
      this.name = name;
      return this;
    }

    public Builder description(@Nonnull FieldGenerator<SpaceDescription> description) {
      this.description = description;
      return this;
    }

    public Builder locked(@Nonnull FieldGenerator<Boolean> locked) {
      this.locked = locked;
      return this;
    }

    public Builder locked(boolean locked) {
      this.locked = ctx -> locked;
      return this;
    }

    public Builder discoverable(@Nonnull FieldGenerator<Boolean> discoverable) {
      this.discoverable = discoverable;
      return this;
    }

    public Builder discoverable(boolean discoverable) {
      this.discoverable = ctx -> discoverable;
      return this;
    }

    public Builder candidatePassword(@Nonnull FieldGenerator<String> candidatePassword) {
      this.candidatePassword = candidatePassword;
      return this;
    }

    public Builder advisorPassword(@Nonnull FieldGenerator<String> advisorPassword) {
      this.advisorPassword = advisorPassword;
      return this;
    }

    public Builder preferences(@Nonnull FieldGenerator<SpacePreferences> preferences) {
      this.preferences = preferences;
      return this;
    }

    public Builder preferences(@Nonnull SpacePreferences preferences) {
      this.preferences = ctx -> preferences;
      return this;
    }

    public @Nonnull SpaceModel build() {
      return new SpaceModel(this);
    }
  }
}
