/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.label;

import io.quarkiverse.bucket4j.runtime.RateLimited;
import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import java.net.URI;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.adapters.rest.label.dto.CreateLabelRequest;
import org.codeberg.lorenzosm.core.adapters.rest.label.dto.GetLabelRequest;
import org.codeberg.lorenzosm.core.adapters.rest.label.dto.ListLabelsRequest;
import org.codeberg.lorenzosm.core.application.dto.label.in.CreateLabelCommand;
import org.codeberg.lorenzosm.core.application.dto.label.in.GetLabelQuery;
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelCursor;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.application.services.label.LabelService;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/labels")
@Tag(name = "labels")
// FIXME: [portability] use a framework-independent solution
@RateLimited(bucket = "group1")
public class LabelResource {

  private final LabelService labelService;
  private final LabelRequestMapper requestMapper;
  private final LabelAuthorizationService authorizationService;

  LabelResource(
      @Nonnull LabelService labelService,
      @Nonnull LabelRequestMapper requestMapper,
      @Nonnull LabelAuthorizationService authorizationService) {
    this.labelService = labelService;
    this.requestMapper = requestMapper;
    this.authorizationService = authorizationService;
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createLabel", description = "Create a label in a space.")
  @APIResponse(
      responseCode = "201",
      description = "The created label.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = LabelDto.class)))
  public Response createLabel(@Valid CreateLabelRequest request) {
    final CreateLabelCommand command = requestMapper.toCommand(request);

    authorizationService.authorizeCreate(command);

    final LabelDto label = labelService.createLabel(command);

    final URI location =
        UriBuilder.fromResource(LabelResource.class)
            .path(LabelResource.class, "getLabel")
            .resolveTemplate("id", label.getId())
            .build();

    return Response.created(location).entity(label).build();
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getLabel", summary = "Retrieve a label by id.")
  public LabelDto getLabel(@Valid @BeanParam GetLabelRequest request) {
    final GetLabelQuery query = requestMapper.toQuery(request);

    final GetLabelQuery authorizedQuery = authorizationService.authorizeGet(query);

    return labelService.getLabel(authorizedQuery);
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "listLabels", summary = "List labels matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of labels.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = LabelsCursoredPageDto.class)))
  public CursoredPageDto<LabelSummaryDto> listLabels(@Valid @BeanParam ListLabelsRequest request) {
    final Query<Label, LabelCursor> query = requestMapper.toQuery(request);

    final Query<Label, LabelCursor> authorizedQuery = authorizationService.authorizeList(query);

    return labelService.listLabels(authorizedQuery);
  }

  @Schema(
      name = "LabelsPage",
      description =
          "A cursored page of labels. More labels may be fetched via cursor-based pagination.")
  abstract static class LabelsCursoredPageDto extends CursoredPageDto<LabelSummaryDto> {}
}
