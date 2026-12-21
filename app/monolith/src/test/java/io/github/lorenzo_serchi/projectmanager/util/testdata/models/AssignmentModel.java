/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import java.math.BigDecimal;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentProgress;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentScore;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FieldGenerator;

public class AssignmentModel {

  // parameters
  private static final double ARCHIVED_PROBABILITY = 0.7;
  private static final double PUBLISHED_PROBABILITY = 0.1;

  // defaults
  private static final FieldGenerator<AssignmentScore> DEFAULT_SCORE =
      ctx -> {
        final BigDecimal value =
            BigDecimal.valueOf(
                ctx.faker()
                        .random()
                        .nextInt(
                            AssignmentScore.MIN_SCORE_VALUE, AssignmentScore.MAX_SCORE_VALUE * 2)
                    / 2);
        return AssignmentScore.of(value)
            .withHonors(
                value.compareTo(BigDecimal.valueOf(AssignmentScore.MAX_SCORE_VALUE)) == 0
                    && ctx.faker().random().nextBoolean())
            .build();
      };
  private static final FieldGenerator<AssignmentProgress> DEFAULT_PROGRESS =
      ctx -> AssignmentProgress.of((byte) (ctx.rng().nextDouble() * 101));
  private static final FieldGenerator<Boolean> DEFAULT_ARCHIVED =
      ctx -> ctx.sampleBernoulli(ARCHIVED_PROBABILITY);
  private static final FieldGenerator<Boolean> DEFAULT_PUBLISHED =
      ctx -> ctx.sampleBernoulli(PUBLISHED_PROBABILITY);

  private final FieldGenerator<AssignmentScore> score;
  private final FieldGenerator<AssignmentProgress> progress;
  private final FieldGenerator<Boolean> archived;
  private final FieldGenerator<Boolean> published;

  private AssignmentModel(@Nonnull Builder builder) {
    score = Objects.requireNonNull(builder.score);
    progress = Objects.requireNonNull(builder.progress);
    archived = Objects.requireNonNull(builder.archived);
    published = Objects.requireNonNull(builder.published);
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static @Nonnull AssignmentModel ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull AssignmentModel ofActive() {
    return newBuilder().archived(false).build();
  }

  public static @Nonnull AssignmentModel ofArchived() {
    return newBuilder().archived(true).build();
  }

  public static @Nonnull AssignmentModel ofHonors() {
    return newBuilder()
        .archived(true)
        .score(AssignmentScore.of(BigDecimal.valueOf(30)).withHonors(true).build())
        .build();
  }

  public static @Nonnull AssignmentModel ofNoHonors() {
    return newBuilder()
        .archived(true)
        .score(ctx ->
            AssignmentScore.of(
                    BigDecimal.valueOf(
                        ctx.faker()
                                .random()
                                .nextInt(
                                    AssignmentScore.MIN_SCORE_VALUE,
                                    AssignmentScore.MAX_SCORE_VALUE * 2)
                            / 2))
                .withHonors(false)
                .build())
        .build();
  }

  public static @Nonnull AssignmentModel ofPublished() {
    return newBuilder().archived(true).published(true).build();
  }

  public static @Nonnull AssignmentModel ofUnpublished() {
    return newBuilder().published(false).build();
  }

  public @Nonnull FieldGenerator<AssignmentScore> score() {
    return score;
  }

  public @Nonnull FieldGenerator<AssignmentProgress> progress() {
    return progress;
  }

  public @Nonnull FieldGenerator<Boolean> archived() {
    return archived;
  }

  public @Nonnull FieldGenerator<Boolean> published() {
    return published;
  }

  public static final class Builder {

    private FieldGenerator<AssignmentScore> score = DEFAULT_SCORE;
    private FieldGenerator<AssignmentProgress> progress = DEFAULT_PROGRESS;
    private FieldGenerator<Boolean> archived = DEFAULT_ARCHIVED;
    private FieldGenerator<Boolean> published = DEFAULT_PUBLISHED;

    private Builder() {}

    public Builder score(@Nonnull FieldGenerator<AssignmentScore> score) {
      this.score = score;
      return this;
    }

    public Builder score(@Nonnull AssignmentScore score) {
      this.score = ctx -> score;
      return this;
    }

    public Builder progress(@Nonnull FieldGenerator<AssignmentProgress> progress) {
      this.progress = progress;
      return this;
    }

    public Builder archived(@Nonnull FieldGenerator<Boolean> archived) {
      this.archived = archived;
      return this;
    }

    public Builder archived(boolean archived) {
      this.archived = ctx -> archived;
      return this;
    }

    public Builder published(@Nonnull FieldGenerator<Boolean> published) {
      this.published = published;
      return this;
    }

    public Builder published(boolean published) {
      this.published = ctx -> published;
      return this;
    }

    public AssignmentModel build() {
      return new AssignmentModel(this);
    }
  }
}
