/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.command;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.core.MediaType;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

// FIXME [portability] Quarkus Rest (resteasy reactive) is not fully compliant to the Jakarta
//  RESTful Web Services 3.1 spec in terms of being able to use @FormParam on EntityPart (see the,
//  as of this writing, open pull request https://github.com/quarkusio/quarkus/pull/41204).
//  Consequently, a resteasy reactive (Quarkus-specific) "@RestForm" is used instead.
@Schema(name = "ResourceCreation", description = "Payload to create a resource.")
public record ResourceCreationRequest(
    @RestForm("assignmentId")
        @PartType(MediaType.APPLICATION_JSON)
        @Schema(
            description = "Identifier of the assignment the resource will be added to.",
            required = true)
        @NotBlank(message = "{resource.creation.assignment_id.blank}")
        String assignmentId,
    @RestForm("metadata")
        @PartType(MediaType.APPLICATION_JSON)
        @Schema(description = "Metadata about the uploaded resources.", required = true)
        @NotNull(message = "{resource.creation.metadata.required}")
        @Valid
        ResourceMetadataDto metadata,
    @RestForm("data")
        @Schema(description = "Data for the resource. Omit it to create a folder.")
        @Nullable
        FileUpload data) {

  @Schema(name = "ResourceMetadata")
  public record ResourceMetadataDto(
      @Schema(
              description =
                  "Name of the resource. Required for folders. For files, if unspecified, the name from the uploaded one will be used.")
          @Size(max = ResourceName.MAX_LENGTH, message = "{resource.creation.name.too_long}")
          @Pattern(
              regexp = ResourceName.ALLOWED_REGEX,
              message = "{resource.creation.name.invalid}")
          @JsonProperty(RESOURCE_NAME_KEY)
          @Nullable
          String resourceName,
      @Schema(
              description =
                  "Identifier of the parent folder. If unspecified, the resource is added to the root directory.")
          @Nullable
          String parentFolderId,
      @Schema(description = "Set of identifiers of the labels to apply to the resource.")
          Set<String> labelIds) {

    public static final String RESOURCE_NAME_KEY = "resourceName";
  }
}
