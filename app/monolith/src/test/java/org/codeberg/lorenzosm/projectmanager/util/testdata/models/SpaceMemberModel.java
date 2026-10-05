/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.Function;
import org.codeberg.lorenzosm.projectmanager.common.util.Pair;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.FieldGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.NullableFieldGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.distributions.CategoricalDistribution;

public class SpaceMemberModel {

  // parameters
  private static final double CANDIDATE_ROLE_PROBABILITY = 0.9;
  private static final double ADVISOR_ROLE_PROBABILITY = 0.1;

  // distributions
  private static final CategoricalDistribution<SpaceRole> ROLE_DISTRIBUTION =
      CategoricalDistribution.of(
          Arrays.stream(SpaceRole.values())
              .map(
                  spaceRole ->
                      new Pair<>(
                          spaceRole,
                          switch (spaceRole) {
                            case ADVISOR -> ADVISOR_ROLE_PROBABILITY;
                            case CANDIDATE -> CANDIDATE_ROLE_PROBABILITY;
                            case ORGANIZER -> 0d;
                          }))
              .toList());

  // defaults
  private static final FieldGenerator<SpaceRole> DEFAULT_ROLE = ctx -> ROLE_DISTRIBUTION.sample();
  private static final Function<SpaceRole, NullableFieldGenerator<Integer>>
      DEFAULT_ACTIVE_ADVISORIES_LIMIT =
          spaceRole ->
              spaceRole == SpaceRole.ADVISOR
                  ? ctx -> ctx.faker().random().nextInt(0, 5)
                  : ctx -> null;

  private final FieldGenerator<SpaceRole> role;
  private final Function<SpaceRole, NullableFieldGenerator<Integer>> activeAdvisoriesLimit;

  private SpaceMemberModel(@Nonnull Builder builder) {
    role = Objects.requireNonNull(builder.role);
    activeAdvisoriesLimit = Objects.requireNonNull(builder.activeAdvisoriesLimit);
  }

  public static @Nonnull SpaceMemberModel ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull FieldGenerator<SpaceRole> role() {
    return role;
  }

  public @Nonnull NullableFieldGenerator<Integer> activeAdvisoriesLimit(
      @Nonnull SpaceRole spaceRole) {
    return activeAdvisoriesLimit.apply(spaceRole);
  }

  public static final class Builder {

    private FieldGenerator<SpaceRole> role = DEFAULT_ROLE;
    private Function<SpaceRole, NullableFieldGenerator<Integer>> activeAdvisoriesLimit =
        DEFAULT_ACTIVE_ADVISORIES_LIMIT;

    private Builder() {}

    public Builder role(@Nonnull FieldGenerator<SpaceRole> role) {
      this.role = role;
      return this;
    }

    public Builder activeAdvisoriesLimit(
        @Nonnull Function<SpaceRole, NullableFieldGenerator<Integer>> activeAdvisoriesLimit) {
      this.activeAdvisoriesLimit = activeAdvisoriesLimit;
      return this;
    }

    public @Nonnull SpaceMemberModel build() {
      return new SpaceMemberModel(this);
    }
  }
}
