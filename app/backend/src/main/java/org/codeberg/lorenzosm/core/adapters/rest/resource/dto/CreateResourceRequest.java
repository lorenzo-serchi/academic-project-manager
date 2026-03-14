/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.resource.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.jboss.resteasy.reactive.PartType;
import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

/*
 * FIXME: [portability] Quarkus Rest (resteasy reactive) is not fully compliant to the Jakarta
 * RESTful Web Services 3.1 spec in terms of being able to use @FormParam on EntityPart (see the,
 * as of this writing, open pull request https://github.com/quarkusio/quarkus/pull/41204).
 *
 * Consequently, a resteasy reactive (Quarkus-specific) "FileUpload" is used instead.
 */
@Schema(name = "ResourceCreation", description = "Payload to create a resource.")
public record CreateResourceRequest(

    @RestForm("metadata")
    @PartType(MediaType.APPLICATION_JSON)
    @Schema(description = "Metadata about the uploaded resource.", required = true)
    @NotNull(message = "{resource.create.metadata.required}")
    @Valid
    @Nonnull ResourceMetadataDto metadata,

    @RestForm("data")
    @Schema(description = "Data for the resource. Omit it to create a folder.")
    @Nullable FileUpload data) {

  @Schema(name = "ResourceMetadata")
  public record ResourceMetadataDto(

      @Schema(
          description = "Identifier of the assignment the resource is to be added to.",
          required = true)
      @NotBlank(message = "{resource.create.metadata.assignment_id.blank}")
      @Nonnull String assignmentId,

      @Schema(
          description =
              "Name of the resource. Required for folders. For files, if unspecified, the name from the uploaded one will be used.")
      @JsonProperty(RESOURCE_NAME_KEY)
      @Nullable String resourceName,

      // TODO: change this (and all incoming json fields) to snake-case
      @Schema(
          description =
              "Identifier of the parent folder. If unspecified, the resource is added to the root directory.")
      @Nullable String parentFolderId) {

    public static final String RESOURCE_NAME_KEY = "resourceName";
  }
}
