/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember;

import com.fasterxml.jackson.databind.JsonNode;
import io.quarkiverse.bucket4j.runtime.RateLimited;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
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
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.command.SpaceMemberCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query.SpaceMemberFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query.SpaceMemberFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.in.query.SpaceMemberListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.spacemember.dto.out.SpaceMemberResponse;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.command.SpaceMemberCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.command.SpaceMemberUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceMembersCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.SpaceMemberService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("space-members")
@Tag(name = "space-members")
// TODO [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
public class SpaceMemberResource {

  private final SpaceMemberService spaceMemberService;
  private final SpaceMemberAuthorizationService authzService;
  private final SpaceMemberRequestMapper requestMapper;
  private final SpaceMemberCapabilitiesFactory capabilitiesFactory;
  private final UserIdentity subject;
  private final IdMapper idMapper;

  @Inject
  public SpaceMemberResource(
      @Nonnull SpaceMemberService spaceMemberService,
      @Nonnull SpaceMemberAuthorizationService authzService,
      @Nonnull SpaceMemberRequestMapper requestMapper,
      @Nonnull SpaceMemberCapabilitiesFactory capabilitiesFactory,
      @Nonnull UserIdentity subject,
      @Nonnull IdMapper idMapper) {
    this.spaceMemberService = spaceMemberService;
    this.authzService = authzService;
    this.requestMapper = requestMapper;
    this.capabilitiesFactory = capabilitiesFactory;
    this.subject = subject;
    this.idMapper = idMapper;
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
              schema = @Schema(implementation = SpaceMemberResponse.class)))
  public Response createSpaceMember(
      @NotNull @Valid SpaceMemberCreationRequest request,
      @Valid @BeanParam SpaceMemberFetchOptionsDto fetchOptionsDto) {
    final UserIdExt creatorUserId = authzService.authorizeSpaceMemberCreation();
    final SpaceMemberCreationCommand creationCmd =
        requestMapper.toCreationCommand(request, creatorUserId);
    final SpaceMemberFetchOptions fetchOptions =
        requestMapper.toFetchOptions(fetchOptionsDto, creatorUserId);

    final SpaceMemberDto spaceMember =
        spaceMemberService.createSpaceMember(creationCmd, fetchOptions);

    final SpaceMemberResponse spaceMemberResponse = toResponse(spaceMember, fetchOptions);
    final URI location =
        UriBuilder.fromResource(SpaceMemberResource.class)
            .path(SpaceMemberResource.class, "getSpaceMember")
            .resolveTemplate("id", spaceMember.id())
            .build();
    return Response.created(location).entity(spaceMemberResponse).build();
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
  public @NotNull CursoredPageDto<@Valid SpaceMemberDto> listSpaceMembers(
      @Valid @BeanParam SpaceMemberListRequest request) {
    final SpaceMemberListQuery query = requestMapper.toListQuery(request);
    final SpaceMemberListQuery authorizedQuery = authzService.authorizeSpaceMemberListQuery(query);
    return spaceMemberService.listSpaceMembers(authorizedQuery);
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getSpaceMember", summary = "Fetch a space member by id.")
  public @NotNull @Valid SpaceMemberResponse getSpaceMember(
      @Valid @BeanParam SpaceMemberFetchRequest request) {
    final SpaceMemberFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final SpaceMemberFetchQuery authorizedQuery =
        authzService.authorizeSpaceMemberFetchQuery(query);
    final SpaceMemberDto spaceMember = spaceMemberService.getSpaceMember(authorizedQuery);
    return toResponse(spaceMember, authorizedQuery.fetchOptions());
  }

  @PATCH
  @Path("{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateSpaceMember", summary = "Update a space member by id.")
  @RequestBody(
      content =
          @Content(
              schema =
                  @Schema(description = "Patch to apply to the space member.", required = true)))
  public @NotNull @Valid SpaceMemberResponse updateSpaceMember(
      @Valid @BeanParam SpaceMemberFetchRequest request,
      @NotNull(message = "{patch.body.required}") JsonNode patch) {
    final SpaceMemberFetchQuery query = requestMapper.toFetchQuery(request.spaceMemberId());
    final SpaceMemberDto existingSpaceMember = spaceMemberService.getSpaceMember(query);
    final SpaceMemberUpdateCommand updateCmd =
        requestMapper.toUpdateCommand(existingSpaceMember, patch);
    final UserIdExt subjectId = authzService.authorizeSpaceMemberUpdate(query.spaceMemberId());
    final SpaceMemberFetchOptions fetchOptions =
        requestMapper.toFetchOptions(request.fetchOptions(), subjectId);

    final SpaceMemberDto updatedSpaceMember =
        spaceMemberService.updateSpaceMember(updateCmd, fetchOptions);

    return toResponse(updatedSpaceMember, fetchOptions);
  }

  @DELETE
  @Path("{id}")
  @Operation(operationId = "deleteSpaceMember", summary = "Delete a space member by id.")
  public void deleteSpaceMember(@PathParam("id") String spaceMemberIdString) {
    final SpaceMemberIdExt spaceMemberId =
        idMapper.toDomainThrowingOnInvalid(
            spaceMemberIdString, SpaceMemberIdExt::of, SpaceMemberException::ofNotFound);
    authzService.authorizeSpaceMemberLeaving(spaceMemberId);
    spaceMemberService.leaveSpace(spaceMemberId);
  }

  private @Nonnull SpaceMemberResponse toResponse(
      @Nonnull SpaceMemberDto spaceMember, @Nonnull SpaceMemberFetchOptions fetchOptions) {
    return new SpaceMemberResponse(
        spaceMember,
        fetchOptions.fieldsToInclude().contains(SpaceMemberFetchOptionalField.CAPABILITIES)
            ? capabilitiesFactory.constructSpaceMemberCapabilities(spaceMember)
            : null);
  }
}
