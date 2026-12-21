/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.application.EntityDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqQuestion;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;

public record FaqEntityDto(
    // non-optional fields
    long id,
    @Nonnull FaqIdExt faqId,
    @Nonnull FaqQuestion question,
    @Nonnull String answerSummary,
    @Nonnull Boolean drafted,
    @Nonnull Instant createdAt,
    @Nullable Instant modifiedAt,
    @Nonnull SpaceIdExt spaceId,
    // optional fields
    @Nullable CursoredPage<LabelEntityDto> labels)
    implements EntityDto {

  private FaqEntityDto(@Nonnull Builder builder) {
    this(
        builder.id,
        builder.faqId,
        builder.question,
        builder.answerSummary,
        builder.drafted,
        builder.createdAt,
        builder.modifiedAt,
        builder.spaceId,
        builder.labels);
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public static final class Builder {
    // non-optional fields
    private long id;
    private FaqIdExt faqId;
    private FaqQuestion question;
    private String answerSummary;
    private Boolean drafted;
    private Instant createdAt;
    private Instant modifiedAt;
    private SpaceIdExt spaceId;
    // optional fields
    private CursoredPage<LabelEntityDto> labels;

    private Builder() {}

    public Builder id(long id) {
      this.id = id;
      return this;
    }

    public Builder faqId(@Nonnull FaqIdExt faqId) {
      this.faqId = faqId;
      return this;
    }

    public Builder question(@Nonnull FaqQuestion question) {
      this.question = question;
      return this;
    }

    public Builder answerSummary(@Nonnull String answerSummary) {
      this.answerSummary = answerSummary;
      return this;
    }

    public Builder drafted(boolean drafted) {
      this.drafted = drafted;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder modifiedAt(@Nullable Instant modifiedAt) {
      this.modifiedAt = modifiedAt;
      return this;
    }

    public Builder spaceId(@Nonnull SpaceIdExt spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder labels(@Nullable CursoredPage<LabelEntityDto> labels) {
      this.labels = labels;
      return this;
    }

    public FaqEntityDto build() {
      return new FaqEntityDto(this);
    }
  }
}
