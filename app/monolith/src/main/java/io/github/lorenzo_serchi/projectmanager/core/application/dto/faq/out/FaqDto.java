/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NonNullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.OptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelsCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqAnswer;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqQuestion;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Faq", description = "A FAQ in a space.")
@JsonDeserialize(builder = FaqDto.Builder.class)
public class FaqDto implements ApplicationDto {

  // non-optional fields
  public static final String ID_KEY = "id";
  public static final String SPACE_ID_KEY = "spaceId";
  public static final String QUESTION_KEY = "question";
  public static final String ANSWER_KEY = "answer";
  public static final String DRAFTED_KEY = "drafted";
  public static final String CREATED_AT_KEY = "createdAt";
  public static final String MODIFIED_AT_KEY = "modifiedAt";
  // optional fields
  public static final String LABELS_KEY = "labels";

  @Schema(description = "Identifier of the FAQ.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "Identifier of the space the FAQ belongs to.", readOnly = true)
  @JsonProperty(SPACE_ID_KEY)
  private final @NotNull String spaceId;

  @Schema(description = "Question of the FAQ.")
  @JsonProperty(QUESTION_KEY)
  @NotBlank(message = "{faq.dto.question.blank}")
  @Size(max = FaqQuestion.MAX_LENGTH, message = "{faq.dto.question.too_long}")
  private final String question;

  @Schema(description = "Answer of the FAQ.")
  @JsonProperty(ANSWER_KEY)
  @NotBlank(message = "{faq.dto.answer.blank}")
  @Size(max = FaqAnswer.MAX_LENGTH, message = "{faq.dto.answer.too_long}")
  private final String answer;

  @Schema(description = "Drafted status of the FAQ.")
  @JsonProperty(DRAFTED_KEY)
  private final @NotNull Boolean drafted;

  @Schema(description = "Creation date of the FAQ.", readOnly = true)
  @JsonProperty(CREATED_AT_KEY)
  private final @NotNull Instant createdAt;

  @Schema(
      description = "Last modification date of the FAQ.",
      required = true,
      nullable = true,
      readOnly = true)
  @JsonProperty(MODIFIED_AT_KEY)
  private final Instant modifiedAt;

  @Schema(
      description = "The first page of labels added to the FAQ (optional field).",
      readOnly = true,
      implementation = LabelsCursoredPageDto.class)
  @JsonProperty(LABELS_KEY)
  private final NonNullableOptionalField<@Valid CursoredPageDto<@Valid LabelDto>> labels;

  @JsonIgnore private final FaqCapabilities<DomainCapability> domainCapabilities;

  private FaqDto(@Nonnull Builder builder) {
    id = builder.id;
    spaceId = builder.spaceId;
    question = builder.question;
    answer = builder.answer;
    drafted = builder.drafted;
    createdAt = builder.createdAt;
    modifiedAt = builder.modifiedAt;
    labels = builder.labels;
    domainCapabilities = builder.domainCapabilities;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String id() {
    return id;
  }

  public @Nonnull String spaceId() {
    return spaceId;
  }

  public @Nonnull String question() {
    return question;
  }

  public @Nonnull String answer() {
    return answer;
  }

  public @Nonnull Boolean drafted() {
    return drafted;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public @Nullable Instant modifiedAt() {
    return modifiedAt;
  }

  public @Nullable NonNullableOptionalField<CursoredPageDto<LabelDto>> labels() {
    return labels;
  }

  public @Nullable FaqCapabilities<DomainCapability> domainCapabilities() {
    return domainCapabilities;
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id, spaceId, question, answer, drafted, createdAt, modifiedAt, labels, domainCapabilities);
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
        && Objects.equals(labels, faqDto.labels)
        && Objects.equals(domainCapabilities, faqDto.domainCapabilities);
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
    private NonNullableOptionalField<CursoredPageDto<LabelDto>> labels;
    private FaqCapabilities<DomainCapability> domainCapabilities;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(SPACE_ID_KEY)
    public Builder spaceId(@Nonnull String spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    @JsonProperty(QUESTION_KEY)
    public Builder question(@Nonnull String question) {
      this.question = question;
      return this;
    }

    @JsonProperty(ANSWER_KEY)
    public Builder answer(@Nonnull String answer) {
      this.answer = answer;
      return this;
    }

    @JsonProperty(DRAFTED_KEY)
    public Builder drafted(@Nonnull Boolean drafted) {
      this.drafted = drafted;
      return this;
    }

    @JsonProperty(CREATED_AT_KEY)
    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    @JsonProperty(MODIFIED_AT_KEY)
    public Builder modifiedAt(@Nullable Instant modifiedAt) {
      this.modifiedAt = modifiedAt;
      return this;
    }

    @JsonProperty(LABELS_KEY)
    public Builder labels(@Nonnull CursoredPageDto<LabelDto> labels) {
      this.labels = OptionalField.of(labels);
      return this;
    }

    @JsonIgnore
    public Builder domainCapabilities(
        @Nullable FaqCapabilities<DomainCapability> domainCapabilities) {
      this.domainCapabilities = domainCapabilities;
      return this;
    }

    public @Nonnull FaqDto build() {
      return new FaqDto(this);
    }
  }
}
