/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqAnswer;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqQuestion;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FieldGenerator;

public final class FaqModel {

  private static final FieldGenerator<FaqQuestion> DEFAULT_QUESTION =
      ctx -> FaqQuestion.of(ctx.faker().lorem().maxLengthSentence(FaqQuestion.MAX_LENGTH));
  private static final FieldGenerator<FaqAnswer> DEFAULT_ANSWER =
      ctx -> FaqAnswer.of(ctx.faker().lorem().maxLengthSentence(FaqAnswer.MAX_LENGTH));
  private static final FieldGenerator<Boolean> DEFAULT_DRAFTED =
      ctx -> ctx.faker().random().nextBoolean();

  private final FieldGenerator<FaqQuestion> question;
  private final FieldGenerator<FaqAnswer> answer;
  private final FieldGenerator<Boolean> drafted;

  private FaqModel(@Nonnull Builder builder) {
    question = Objects.requireNonNull(builder.question);
    answer = Objects.requireNonNull(builder.answer);
    drafted = Objects.requireNonNull(builder.drafted);
  }

  public static @Nonnull FaqModel ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull FaqModel ofDrafted() {
    return newBuilder().drafted(true).build();
  }

  public static @Nonnull FaqModel ofUndrafted() {
    return newBuilder().drafted(false).build();
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull FieldGenerator<FaqQuestion> question() {
    return question;
  }

  public @Nonnull FieldGenerator<FaqAnswer> answer() {
    return answer;
  }

  public @Nonnull FieldGenerator<Boolean> drafted() {
    return drafted;
  }

  public static final class Builder {

    private FieldGenerator<FaqQuestion> question = DEFAULT_QUESTION;
    private FieldGenerator<FaqAnswer> answer = DEFAULT_ANSWER;
    private FieldGenerator<Boolean> drafted = DEFAULT_DRAFTED;

    private Builder() {}

    public Builder question(@Nonnull FieldGenerator<FaqQuestion> question) {
      this.question = question;
      return this;
    }

    public Builder question(@Nonnull FaqQuestion question) {
      this.question = ctx -> question;
      return this;
    }

    public Builder answer(@Nonnull FieldGenerator<FaqAnswer> answer) {
      this.answer = answer;
      return this;
    }

    public Builder drafted(@Nonnull FieldGenerator<Boolean> drafted) {
      this.drafted = drafted;
      return this;
    }

    public Builder drafted(boolean drafted) {
      this.drafted = ctx -> drafted;
      return this;
    }

    public @Nonnull FaqModel build() {
      return new FaqModel(this);
    }
  }
}
