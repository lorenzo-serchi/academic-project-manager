/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import java.util.Arrays;
import io.github.lorenzo_serchi.projectmanager.common.util.Pair;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskStatement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicBody;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicUrgency;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FieldGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.distributions.CategoricalDistribution;

public final class TopicModel {

  // parameters
  private static final double LOW_URGENCY_PROBABILITY = 0.3;
  private static final double NORMAL_URGENCY_PROBABILITY = 0.5;
  private static final double HIGH_URGENCY_PROBABILITY = 0.2;

  // distributions
  private static final CategoricalDistribution<TopicUrgency> TOPIC_URGENCY_DISTRIBUTION =
      CategoricalDistribution.of(
          Arrays.stream(TopicUrgency.values())
              .map(topicUrgency ->
                  new Pair<>(
                      topicUrgency,
                      switch (topicUrgency) {
                        case LOW -> LOW_URGENCY_PROBABILITY;
                        case NORMAL -> NORMAL_URGENCY_PROBABILITY;
                        case HIGH -> HIGH_URGENCY_PROBABILITY;
                      }))
              .toList());

  // defaults
  private static final FieldGenerator<TopicTitle> DEFAULT_TITLE =
      ctx -> TopicTitle.of(ctx.faker().lorem().maxLengthSentence(TopicTitle.MAX_LENGTH));
  private static final FieldGenerator<TopicBody> DEFAULT_BODY =
      ctx -> TopicBody.of(ctx.faker().lorem().maxLengthSentence(TaskStatement.MAX_LENGTH));
  private static final FieldGenerator<TopicUrgency> DEFAULT_URGENCY =
      TOPIC_URGENCY_DISTRIBUTION::sample;

  private final FieldGenerator<TopicTitle> title;
  private final FieldGenerator<TopicBody> body;
  private final FieldGenerator<TopicUrgency> urgency;

  private TopicModel(@Nonnull Builder builder) {
    title = builder.title;
    body = builder.body;
    urgency = builder.urgency;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static @Nonnull TopicModel ofDefault() {
    return newBuilder().build();
  }

  public @Nonnull FieldGenerator<TopicTitle> title() {
    return title;
  }

  public @Nonnull FieldGenerator<TopicBody> body() {
    return body;
  }

  public @Nonnull FieldGenerator<TopicUrgency> urgency() {
    return urgency;
  }

  public static final class Builder {

    private FieldGenerator<TopicTitle> title = DEFAULT_TITLE;
    private FieldGenerator<TopicBody> body = DEFAULT_BODY;
    private FieldGenerator<TopicUrgency> urgency = DEFAULT_URGENCY;

    private Builder() {}

    public Builder title(@Nonnull FieldGenerator<TopicTitle> title) {
      this.title = title;
      return this;
    }

    public Builder body(@Nonnull FieldGenerator<TopicBody> body) {
      this.body = body;
      return this;
    }

    public Builder urgency(@Nonnull FieldGenerator<TopicUrgency> urgency) {
      this.urgency = urgency;
      return this;
    }

    public @Nonnull TopicModel build() {
      return new TopicModel(this);
    }
  }
}
