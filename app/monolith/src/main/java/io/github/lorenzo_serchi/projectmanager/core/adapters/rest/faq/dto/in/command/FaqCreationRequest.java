/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqAnswer;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqQuestion;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "FaqCreation", description = "Payload to create a FAQ in a space.")
public record FaqCreationRequest(
    @Schema(description = "Identifier of the space to create the FAQ in.", required = true)
        @NotBlank(message = "{faq.creation.space_id.blank}")
        String spaceId,
    @Schema(description = "Question of the FAQ.", required = true)
        @NotBlank(message = "{faq.creation.question.blank}")
        @Size(max = FaqQuestion.MAX_LENGTH, message = "{faq.creation.question.too_long}")
        String question,
    @Schema(description = "Answer of the FAQ.", required = true)
        @NotBlank(message = "{faq.creation.answer.blank}")
        @Size(max = FaqAnswer.MAX_LENGTH, message = "{faq.creation.answer.too_long}")
        String answer,
    @Schema(description = "Set of identifiers of the labels to apply to the FAQ.")
        Set<String> labelIds,
    @Schema(description = "Drafted status of the FAQ.", defaultValue = DEFAULT_DRAFTED_STRING)
        Boolean drafted) {

  private static final String DEFAULT_DRAFTED_STRING = "true";
  private static final boolean DEFAULT_DRAFTED = Boolean.parseBoolean(DEFAULT_DRAFTED_STRING);

  public FaqCreationRequest {
    if (drafted == null) {
      drafted = DEFAULT_DRAFTED;
    }
  }
}
