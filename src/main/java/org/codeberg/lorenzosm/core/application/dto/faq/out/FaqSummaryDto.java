/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.faq.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "FaqSummary", description = "Essential information of a FAQ (read-only).")
@JsonDeserialize(builder = FaqSummaryDto.Builder.class)
public class FaqSummaryDto implements ApplicationDto {

  /** The cutoff length for the answer. */
  public static final int ANSWER_SUMMARY_CUTOFF = 200;

  @Schema(description = "Identifier of the FAQ.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Question of the FAQ.", readOnly = true)
  private final @NotNull String question;

  @Schema(
      description = "The first " + ANSWER_SUMMARY_CUTOFF + " characters of the answer of the FAQ.",
      readOnly = true)
  private final @NotNull String answerSummary;

  @Schema(description = "Drafted status of the FAQ.", readOnly = true)
  private final boolean drafted;

  @Schema(description = "Last modification date of the FAQ.", readOnly = true)
  private final @NotNull Instant modifiedAt;

  @Schema(description = "Labels added to the FAQ.", readOnly = true)
  private final @NotNull Set<LabelSummaryDto> labels;

  private FaqSummaryDto(Builder builder) {
    id = builder.id;
    question = builder.question;
    answerSummary = builder.answerSummary;
    drafted = builder.drafted;
    modifiedAt = builder.modifiedAt;
    labels = builder.labels;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull String getQuestion() {
    return question;
  }

  public @Nonnull String getAnswerSummary() {
    return answerSummary;
  }

  public boolean getDrafted() {
    return drafted;
  }

  public @Nonnull Instant getModifiedAt() {
    return modifiedAt;
  }

  public @Nonnull Set<LabelSummaryDto> getLabels() {
    return labels;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof FaqSummaryDto that)) return false;
    return drafted == that.drafted
        && Objects.equals(id, that.id)
        && Objects.equals(question, that.question)
        && Objects.equals(answerSummary, that.answerSummary)
        && Objects.equals(modifiedAt, that.modifiedAt)
        && Objects.equals(labels, that.labels);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, question, answerSummary, drafted, modifiedAt, labels);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String question;
    private String answerSummary;
    private Boolean drafted;
    private Instant modifiedAt;
    private Set<LabelSummaryDto> labels;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder question(@Nonnull String question) {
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

    public Builder modifiedAt(@Nonnull Instant modifiedAt) {
      this.modifiedAt = modifiedAt;
      return this;
    }

    public Builder labels(@Nonnull Set<LabelSummaryDto> labels) {
      this.labels = labels;
      return this;
    }

    public FaqSummaryDto build() {
      return new FaqSummaryDto(this);
    }
  }
}
