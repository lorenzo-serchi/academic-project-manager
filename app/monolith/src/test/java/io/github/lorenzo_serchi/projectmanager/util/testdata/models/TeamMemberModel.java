/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FieldGenerator;

public class TeamMemberModel {

  // parameters
  private static final double LEADER_PUBLISHING_CONSENT_PROBABILITY = 0.8;
  private static final double COLLABORATOR_PUBLISHING_CONSENT_PROBABILITY = 0.7;

  // defaults
  private static final FieldGenerator<Boolean> DEFAULT_LEADER_PUBLISHING_CONSENT =
      ctx -> ctx.sampleBernoulli(LEADER_PUBLISHING_CONSENT_PROBABILITY);
  private static final FieldGenerator<Boolean> DEFAULT_COLLABORATOR_PUBLISHING_CONSENT =
      ctx -> ctx.sampleBernoulli(COLLABORATOR_PUBLISHING_CONSENT_PROBABILITY);

  private final FieldGenerator<Boolean> leaderPublishingConsent;
  private final FieldGenerator<Boolean> collaboratorPublishingConsent;

  private TeamMemberModel(@Nonnull Builder builder) {
    leaderPublishingConsent = Objects.requireNonNull(builder.leaderPublishingConsent);
    collaboratorPublishingConsent = Objects.requireNonNull(builder.collaboratorPublishingConsent);
  }

  public static @Nonnull TeamMemberModel ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull TeamMemberModel ofConsenting() {
    return newBuilder().leaderPublishingConsent(true).collaboratorPublishingConsent(true).build();
  }

  public static @Nonnull TeamMemberModel ofNotConsenting() {
    return newBuilder().leaderPublishingConsent(false).collaboratorPublishingConsent(false).build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull FieldGenerator<Boolean> leaderPublishingConsent() {
    return leaderPublishingConsent;
  }

  public @Nonnull FieldGenerator<Boolean> collaboratorPublishingConsent() {
    return collaboratorPublishingConsent;
  }

  public static final class Builder {

    private FieldGenerator<Boolean> leaderPublishingConsent = DEFAULT_LEADER_PUBLISHING_CONSENT;
    private FieldGenerator<Boolean> collaboratorPublishingConsent =
        DEFAULT_COLLABORATOR_PUBLISHING_CONSENT;

    private Builder() {}

    public Builder leaderPublishingConsent(
        @Nonnull FieldGenerator<Boolean> leaderPublishingConsent) {
      this.leaderPublishingConsent = leaderPublishingConsent;
      return this;
    }

    public Builder leaderPublishingConsent(boolean leaderPublishingConsent) {
      this.leaderPublishingConsent = ctx -> leaderPublishingConsent;
      return this;
    }

    public Builder collaboratorPublishingConsent(
        @Nonnull FieldGenerator<Boolean> collaboratorPublishingConsent) {
      this.collaboratorPublishingConsent = collaboratorPublishingConsent;
      return this;
    }

    public Builder collaboratorPublishingConsent(boolean collaboratorPublishingConsent) {
      this.collaboratorPublishingConsent = ctx -> collaboratorPublishingConsent;
      return this;
    }

    public @Nonnull TeamMemberModel build() {
      return new TeamMemberModel(this);
    }
  }
}
