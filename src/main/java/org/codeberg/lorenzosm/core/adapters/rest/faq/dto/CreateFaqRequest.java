/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.faq.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqAnswer;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqQuestion;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "FaqCreation", description = "Payload to create a FAQ in a space.")
public record CreateFaqRequest(

    @Schema(description = "Identifier of the space to create the FAQ in.", required = true)
    @NotBlank(message = "{faq.create.space_id.blank}")
    @Nonnull String spaceId,

    @Schema(description = "Question of the FAQ.", required = true)
    @NotBlank(message = "{faq.create.question.blank}")
    @Size(max = FaqQuestion.MAX_TEXT_LENGTH, message = "{faq.create.question.too_long}")
    @Nonnull String question,

    @Schema(description = "Answer of the FAQ.", required = true)
    @NotBlank(message = "{faq.create.answer.blank}")
    @Size(max = FaqAnswer.MAX_TEXT_LENGTH, message = "{faq.create.answer.too_long}")
    @Nonnull String answer,

    @Schema(description = "Drafted status of the FAQ.", defaultValue = "true")
    @Nonnull Boolean drafted,

    @Schema(description = "Set of identifiers of the labels to apply to the FAQ.")
    @Nonnull Set<String> labelIds) {

  public CreateFaqRequest {
    if(drafted == null){
      drafted = false;
    }
  }
}
