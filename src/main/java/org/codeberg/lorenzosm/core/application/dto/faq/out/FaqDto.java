/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.faq.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqAnswer;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqQuestion;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Faq", description = "A FAQ in a space.")
@JsonDeserialize(builder = FaqDto.Builder.class)
public class FaqDto implements ApplicationDto {

  @Schema(description = "Identifier of the FAQ.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Identifier of the space the FAQ belongs to.", readOnly = true)
  private final @NotNull String spaceId;

  @Schema(description = "Question of the FAQ.")
  @NotBlank(message = "{faq.dto.question.blank}")
  @Size(max = FaqQuestion.MAX_TEXT_LENGTH, message = "{faq.dto.question.too_long}")
  private final String question;

  @Schema(description = "Answer of the FAQ.")
  @NotBlank(message = "{faq.dto.answer.blank}")
  @Size(max = FaqAnswer.MAX_TEXT_LENGTH, message = "{faq.dto.answer.too_long}")
  private final String answer;

  @Schema(description = "Drafted status of the FAQ.")
  private final @NotNull Boolean drafted;

  @Schema(description = "Creation date of the FAQ.", readOnly = true)
  private final @NotNull Instant createdAt;

  @Schema(description = "Last modification date of the FAQ.", readOnly = true)
  private final @NotNull Instant modifiedAt;

  @Schema(description = "Labels added to the FAQ.", readOnly = true)
  private final @NotNull Set<LabelSummaryDto> labels;

  private FaqDto(Builder builder) {
    id = builder.id;
    spaceId = builder.spaceId;
    question = builder.question;
    answer = builder.answer;
    drafted = builder.drafted;
    createdAt = builder.createdAt;
    modifiedAt = builder.modifiedAt;
    labels = builder.labels;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public static Builder newBuilder(@Nonnull FaqDto copy) {
    Builder builder = new Builder();
    builder.id = copy.getId();
    builder.spaceId = copy.getSpaceId();
    builder.question = copy.getQuestion();
    builder.answer = copy.getAnswer();
    builder.drafted = copy.getDrafted();
    builder.createdAt = copy.getCreatedAt();
    builder.modifiedAt = copy.getModifiedAt();
    builder.labels = Set.copyOf(copy.getLabels());
    return builder;
  }

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull String getSpaceId() {
    return spaceId;
  }

  public @Nonnull String getQuestion() {
    return question;
  }

  public @Nonnull String getAnswer() {
    return answer;
  }

  public @Nonnull Boolean getDrafted() {
    return drafted;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull Instant getModifiedAt() {
    return modifiedAt;
  }

  public @Nonnull Set<LabelSummaryDto> getLabels() {
    return labels;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof FaqDto faqDto)) return false;
    return Objects.equals(id, faqDto.id)
        && Objects.equals(spaceId, faqDto.spaceId)
        && Objects.equals(question, faqDto.question)
        && Objects.equals(answer, faqDto.answer)
        && Objects.equals(drafted, faqDto.drafted)
        && Objects.equals(createdAt, faqDto.createdAt)
        && Objects.equals(modifiedAt, faqDto.modifiedAt)
        && Objects.equals(labels, faqDto.labels);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, spaceId, question, answer, drafted, createdAt, modifiedAt, labels);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String spaceId;
    private String question;
    private String answer;
    private Boolean drafted;
    private Instant createdAt;
    private Instant modifiedAt;
    private Set<LabelSummaryDto> labels;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder spaceId(@Nonnull String spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public Builder question(@Nonnull String question) {
      this.question = question;
      return this;
    }

    public Builder answer(@Nonnull String answer) {
      this.answer = answer;
      return this;
    }

    public Builder drafted(@Nonnull Boolean drafted) {
      this.drafted = drafted;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder modifiedAt(@Nonnull Instant modifiedAt) {
      this.modifiedAt = modifiedAt;
      return this;
    }

    public Builder labels(@Nonnull Set<LabelSummaryDto> labels) {
      this.labels = labels;
      return this;
    }

    public FaqDto build() {
      return new FaqDto(this);
    }
  }
}
