/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import java.util.Arrays;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.util.Pair;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberAbout;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceRole;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FieldGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.NullableFieldGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.distributions.CategoricalDistribution;

public class SpaceMemberModel {

  // parameters
  private static final double CANDIDATE_ROLE_PROBABILITY = 0.9;
  private static final double ADVISOR_ROLE_PROBABILITY = 0.1;

  // distributions
  private static final CategoricalDistribution<SpaceRole> ROLE_DISTRIBUTION =
      CategoricalDistribution.of(
          Arrays.stream(SpaceRole.values())
              .map(spaceRole ->
                  new Pair<>(
                      spaceRole,
                      switch (spaceRole) {
                        case ADVISOR -> ADVISOR_ROLE_PROBABILITY;
                        case CANDIDATE -> CANDIDATE_ROLE_PROBABILITY;
                        case ORGANIZER -> 0d;
                      }))
              .toList());

  // defaults
  private static final FieldGenerator<SpaceRole> DEFAULT_ROLE = ROLE_DISTRIBUTION::sample;
  private static final FieldGenerator<SpaceMemberAbout> DEFAULT_ABOUT =
      ctx ->
          SpaceMemberAbout.of(ctx.faker().lorem().maxLengthSentence(SpaceMemberAbout.MAX_LENGTH));
  private static final FieldGenerator<Integer> DEFAULT_ACTIVE_ADVISORIES_LIMIT =
      ctx -> ctx.faker().random().nextInt(0, SpaceMember.MAX_ACTIVE_ADVISORIES_LIMIT);

  private final FieldGenerator<SpaceRole> role;
  private final FieldGenerator<SpaceMemberAbout> about;
  private final FieldGenerator<Integer> activeAdvisoriesLimit;

  private SpaceMemberModel(@Nonnull Builder builder) {
    role = Objects.requireNonNull(builder.role);
    about = Objects.requireNonNull(builder.about);
    activeAdvisoriesLimit = Objects.requireNonNull(builder.activeAdvisoriesLimit);
  }

  public static @Nonnull SpaceMemberModel ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull SpaceMemberModel ofAdvisor() {
    return newBuilder().role(SpaceRole.ADVISOR).build();
  }

  public static @Nonnull SpaceMemberModel ofAvailableAdvisor() {
    return newBuilder()
        .role(SpaceRole.ADVISOR)
        .activeAdvisoriesLimit(
            ctx -> ctx.faker().random().nextInt(1, SpaceMember.MAX_ACTIVE_ADVISORIES_LIMIT))
        .build();
  }

  public static @Nonnull SpaceMemberModel ofUnAvailableAdvisor() {
    return newBuilder().role(SpaceRole.ADVISOR).activeAdvisoriesLimit(0).build();
  }

  public static @Nonnull SpaceMemberModel ofCandidate() {
    return newBuilder().role(SpaceRole.CANDIDATE).build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull FieldGenerator<SpaceRole> role() {
    return role;
  }

  public @Nonnull FieldGenerator<SpaceMemberAbout> about() {
    return about;
  }

  public @Nonnull NullableFieldGenerator<Integer> activeAdvisoriesLimit(
      @Nonnull SpaceRole spaceRole) {
    return spaceRole == SpaceRole.ADVISOR ? activeAdvisoriesLimit::generate : ctx -> null;
  }

  public @Nonnull FieldGenerator<Integer> activeAdvisoriesLimit() {
    return activeAdvisoriesLimit;
  }

  public static final class Builder {

    private FieldGenerator<SpaceRole> role = DEFAULT_ROLE;
    private FieldGenerator<SpaceMemberAbout> about = DEFAULT_ABOUT;
    private FieldGenerator<Integer> activeAdvisoriesLimit = DEFAULT_ACTIVE_ADVISORIES_LIMIT;

    private Builder() {}

    public Builder role(@Nonnull FieldGenerator<SpaceRole> role) {
      this.role = role;
      return this;
    }

    public Builder role(@Nonnull SpaceRole role) {
      this.role = ctx -> role;
      return this;
    }

    public Builder about(@Nonnull FieldGenerator<SpaceMemberAbout> about) {
      this.about = about;
      return this;
    }

    public Builder activeAdvisoriesLimit(@Nonnull FieldGenerator<Integer> activeAdvisoriesLimit) {
      this.activeAdvisoriesLimit = activeAdvisoriesLimit;
      return this;
    }

    public Builder activeAdvisoriesLimit(int activeAdvisoriesLimit) {
      this.activeAdvisoriesLimit = ctx -> activeAdvisoriesLimit;
      return this;
    }

    public @Nonnull SpaceMemberModel build() {
      return new SpaceMemberModel(this);
    }
  }
}
