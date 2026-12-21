/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqAnswer;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqQuestion;

public final class FaqUpdateCommand {
  private final FaqIdExt faqId;
  private final NonNullableUpdate<FaqQuestion> question;
  private final NonNullableUpdate<FaqAnswer> answer;
  private final NonNullableUpdate<Boolean> drafted;

  private FaqUpdateCommand(Builder builder) {
    faqId = Objects.requireNonNull(builder.faqId);
    question = builder.question;
    answer = builder.answer;
    drafted = builder.drafted;
  }

  public static Builder newBuilder(@Nonnull FaqIdExt faqId) {
    return new Builder(faqId);
  }

  public @Nonnull FaqIdExt faqId() {
    return faqId;
  }

  public @Nullable NonNullableUpdate<FaqQuestion> question() {
    return question;
  }

  public @Nullable NonNullableUpdate<FaqAnswer> answer() {
    return answer;
  }

  public @Nullable NonNullableUpdate<Boolean> drafted() {
    return drafted;
  }

  public static final class Builder {

    private final FaqIdExt faqId;
    private NonNullableUpdate<FaqQuestion> question;
    private NonNullableUpdate<FaqAnswer> answer;
    private NonNullableUpdate<Boolean> drafted;

    private Builder(@Nonnull FaqIdExt faqId) {
      this.faqId = faqId;
    }

    public Builder question(@Nonnull FaqQuestion question) {
      this.question = NonNullableUpdate.of(question);
      return this;
    }

    public Builder answer(@Nonnull FaqAnswer answer) {
      this.answer = NonNullableUpdate.of(answer);
      return this;
    }

    public Builder drafted(boolean drafted) {
      this.drafted = NonNullableUpdate.of(drafted);
      return this;
    }

    public FaqUpdateCommand build() {
      return new FaqUpdateCommand(this);
    }
  }
}
