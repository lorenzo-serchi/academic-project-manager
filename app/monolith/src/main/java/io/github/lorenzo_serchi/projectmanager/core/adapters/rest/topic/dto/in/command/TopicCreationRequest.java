/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out.TopicUrgencyDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicBody;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicTitle;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "TopicCreation", description = "Payload to create a topic.")
public record TopicCreationRequest(
    @Schema(
            description = "Identifier of the assignment the topic is to be created in.",
            required = true)
        @NotBlank(message = "{topic.creation.assignment_id.blank}")
        String assignmentId,
    @Schema(description = "Title of the topic.", required = true)
        @NotBlank(message = "{topic.creation.title.blank}")
        @Size(max = TopicTitle.MAX_LENGTH, message = "{topic.creation.title.too_long}")
        String title,
    @Schema(description = "Body of the topic.", required = true)
        @NotBlank(message = "{topic.creation.body.blank}")
        @Size(max = TopicBody.MAX_LENGTH, message = "{topic.creation..too_long}")
        String body,
    @Schema(description = "Identifiers of the labels to apply to the topic.") Set<String> labelIds,
    @Schema(
            description = "Urgency level of the topic.",
            defaultValue = DEFAULT_URGENCY_LEVEL_STRING)
        TopicUrgencyDto urgency) {

  public static final String DEFAULT_URGENCY_LEVEL_STRING = "LOW";
  public static final TopicUrgencyDto DEFAULT_URGENCY_LEVEL;

  static {
    DEFAULT_URGENCY_LEVEL = TopicUrgencyDto.valueOf(DEFAULT_URGENCY_LEVEL_STRING);
  }

  public TopicCreationRequest {
    if (urgency == null) {
      urgency = DEFAULT_URGENCY_LEVEL;
    }
  }
}
