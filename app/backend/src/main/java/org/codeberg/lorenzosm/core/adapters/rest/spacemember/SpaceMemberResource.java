/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.spacemember;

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
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.adapters.rest.spacemember.dto.CreateSpaceMemberRequest;
import org.codeberg.lorenzosm.core.adapters.rest.spacemember.dto.GetSpaceMemberRequest;
import org.codeberg.lorenzosm.core.adapters.rest.spacemember.dto.ListSpaceMembersRequest;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.CreateSpaceMemberCommand;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.GetSpaceMemberQuery;
import org.codeberg.lorenzosm.core.application.dto.spacemember.in.SpaceMemberCursor;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberDto;
import org.codeberg.lorenzosm.core.application.services.spacemember.SpaceMemberService;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/space-members")
@Tag(name = "space-members")
// FIXME: [portability] use a framework-independent solution
@RateLimited(bucket = "group1")
public class SpaceMemberResource {

  private final SpaceMemberService spaceMemberService;
  private final SpaceMemberAuthorizationService authorizationService;
  private final SpaceMemberRequestMapper requestMapper;

  @Inject
  SpaceMemberResource(
      @Nonnull SpaceMemberService spaceMemberService,
      @Nonnull SpaceMemberAuthorizationService authorizationService,
      @Nonnull SpaceMemberRequestMapper requestMapper) {
    this.spaceMemberService = spaceMemberService;
    this.authorizationService = authorizationService;
    this.requestMapper = requestMapper;
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createSpaceMember", summary = "Add a member to a space.")
  @APIResponse(
      responseCode = "201",
      description = "The created space member.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = SpaceMemberDto.class)))
  public Response createSpaceMember(@Valid CreateSpaceMemberRequest request) {
    final UserId subjectId = authorizationService.authorizeCreate();

    final CreateSpaceMemberCommand command = requestMapper.toCommand(request, subjectId);

    final SpaceMemberDto spaceMember = spaceMemberService.createSpaceMember(command);

    final URI location =
        UriBuilder.fromResource(SpaceMemberResource.class)
            .path(SpaceMemberResource.class, "getSpaceMember")
            .resolveTemplate("id", spaceMember.getId())
            .build();

    return Response.created(location).entity(spaceMember).build();
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "listSpaceMembers",
      summary = "List space members matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of space members.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = SpaceMembersCursoredPageDto.class)))
  public CursoredPageDto<SpaceMemberDto> listSpaceMembers(
      @Valid @BeanParam ListSpaceMembersRequest request) {
    final Query<SpaceMember, SpaceMemberCursor> query = requestMapper.toQuery(request);

    final Query<SpaceMember, SpaceMemberCursor> authorizedQuery =
        authorizationService.authorizeList(query);

    return spaceMemberService.listSpaceMembers(authorizedQuery);
  }

  @GET
  @Path("/{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getSpaceMember", summary = "Retrieve a space member by id.")
  public SpaceMemberDto getSpaceMember(@Valid GetSpaceMemberRequest request) {
    final GetSpaceMemberQuery query = requestMapper.toQuery(request);

    final GetSpaceMemberQuery authorizedQuery = authorizationService.authorizeGet(query);

    return spaceMemberService.getSpaceMember(authorizedQuery);
  }

  // TODO: use JSON-P instead of com.github.fge.jsonpatch.JsonMergePatch
  @PATCH
  @Path("/{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateSpaceMember", summary = "Update a space member by id.")
  public SpaceMemberDto updateSpaceMember(
      @PathParam("id")
      @Parameter(name = "Identifier of the space member.", required = true)
      @NotBlank(message = "{space_member.update.space_member_id.blank}")
      @Nonnull String spaceMemberId,

      @Parameter(name = "Patch to apply.", required = true)
      @NotNull(message = "{patch.body.required}")
      @Nonnull JsonMergePatch jsonMergePatch) {
    throw new UnsupportedOperationException();
    // TODO: implement
  }

  //TODO: DELETE space-members/{id}

  @Schema(
      name = "SpaceMembersPage",
      description =
          "A cursored page of space members. More space members may be fetched via cursor-based pagination.")
  abstract static class SpaceMembersCursoredPageDto extends CursoredPageDto<SpaceMemberDto> {}
}
