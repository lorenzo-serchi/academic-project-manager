/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.space;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;
import io.quarkiverse.bucket4j.runtime.RateLimited;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import java.net.URI;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.adapters.rest.space.dto.CreateSpaceRequest;
import org.codeberg.lorenzosm.core.adapters.rest.space.dto.GetSpaceRequest;
import org.codeberg.lorenzosm.core.adapters.rest.space.dto.ListSpacesRequest;
import org.codeberg.lorenzosm.core.application.dto.space.in.CreateSpaceCommand;
import org.codeberg.lorenzosm.core.application.dto.space.in.GetSpaceQuery;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceCursor;
import org.codeberg.lorenzosm.core.application.dto.space.in.UpdateSpaceCommand;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceDto;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceSummaryDto;
import org.codeberg.lorenzosm.core.application.services.space.SpaceService;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/spaces")
@Tag(name = "spaces")
// FIXME: [portability] use a framework-independent solution
@RateLimited(bucket = "group1")
public class SpaceResource {

  private final SpaceService spaceService;
  private final SpaceAuthorizationService authorizationService;
  private final SpaceRequestMapper requestMapper;
  private final LoggedUser subject;

  @Inject
  SpaceResource(
      @Nonnull SpaceService spaceService,
      @Nonnull SpaceAuthorizationService authorizationService,
      @Nonnull SpaceRequestMapper requestMapper,
      @Nonnull LoggedUser subject) {
    this.spaceService = spaceService;
    this.authorizationService = authorizationService;
    this.requestMapper = requestMapper;
    this.subject = subject;
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createSpace", summary = "Create a space.")
  @APIResponse(
      responseCode = "201",
      description = "The created space.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = SpaceDto.class)))
  public Response createSpace(@Valid CreateSpaceRequest creationRequest) {
    final UserId subjectId = authorizationService.authorizeCreate();

    final CreateSpaceCommand createCommand = requestMapper.toCommand(creationRequest, subjectId);

    final SpaceDto space = spaceService.createSpace(createCommand);

    final URI location =
        UriBuilder.fromResource(SpaceResource.class)
            .path(SpaceResource.class, "getSpace")
            .resolveTemplate("id", space.getId())
            .build();

    return Response.created(location).entity(space).build();
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "listSpaces", summary = "List spaces matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of spaces.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = SpacesCursoredPageDto.class)))
  public CursoredPageDto<SpaceSummaryDto> listSpaces(@Valid @BeanParam ListSpacesRequest request) {
    final Query<Space, SpaceCursor> query = requestMapper.toQuery(request, subject.getId());

    if (query == null) {
      return CursoredPageDto.emptyPage();
    }

    final Query<Space, SpaceCursor> authorizedQuery = authorizationService.authorizeList(query);

    return spaceService.listSpaces(authorizedQuery);
  }

  @GET
  @Path("/{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getSpace", summary = "Retrieve a space by id.")
  public SpaceDto getSpace(@Valid @BeanParam GetSpaceRequest request) {
    final GetSpaceQuery query = requestMapper.toQuery(request);

    final GetSpaceQuery authorizedQuery = authorizationService.authorizeGet(query);

    return spaceService.getSpace(authorizedQuery);
  }

  // TODO: use JSON-P instead of com.github.fge.jsonpatch.JsonMergePatch
  @PATCH
  @Path("/{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateSpace", summary = "Update a space by id.")
  public SpaceDto updateSpace(
      @PathParam("id")
          @Parameter(description = "Identifier of the space.", required = true)
          @NotBlank(message = "{space.update.space_id.blank}")
          @Nonnull
          String spaceId,
      @Schema(description = "Patch to apply.", required = true)
          @NotNull(message = "{common.patch.body.required}")
          @Nonnull
          JsonMergePatch jsonMergePatch) {
    final SpaceDto space = getSpace(new GetSpaceRequest(spaceId));
    final UpdateSpaceCommand update = requestMapper.toCommand(space, jsonMergePatch);

    authorizationService.authorizeUpdate(space);

    return spaceService.updateSpace(update);
  }

  // TODO: DELETE spaces/{id}

  @Schema(
      name = "SpacesPage",
      description =
          "A cursored page of spaces. More spaces may be fetched via cursor-based pagination.")
  abstract static class SpacesCursoredPageDto extends CursoredPageDto<SpaceSummaryDto> {}
}
