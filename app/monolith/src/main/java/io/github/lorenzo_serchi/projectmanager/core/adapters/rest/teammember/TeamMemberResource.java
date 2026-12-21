/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember;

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
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in.TeamMemberFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.in.TeamMemberListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.teammember.dto.out.TeamMemberResponse;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.command.TeamMemberUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.in.query.TeamMemberListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.out.TeamMemberDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.teammember.out.TeamMembersCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.TeamMemberService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMemberIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("team-members")
@Tag(name = "team-members")
// TODO [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
public class TeamMemberResource {

  private final TeamMemberService teamMemberService;
  private final TeamMemberAuthorizationService authzService;
  private final TeamMemberRequestMapper requestMapper;
  private final TeamMemberCapabilitiesFactory capabilitiesFactory;
  private final UserIdentity subject;
  private final IdMapper idMapper;

  @Inject
  public TeamMemberResource(
      @Nonnull TeamMemberService teamMemberService,
      @Nonnull TeamMemberAuthorizationService authzService,
      @Nonnull TeamMemberRequestMapper requestMapper,
      @Nonnull TeamMemberCapabilitiesFactory capabilitiesFactory,
      @Nonnull UserIdentity subject,
      @Nonnull IdMapper idMapper) {
    this.teamMemberService = teamMemberService;
    this.authzService = authzService;
    this.requestMapper = requestMapper;
    this.capabilitiesFactory = capabilitiesFactory;
    this.subject = subject;
    this.idMapper = idMapper;
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "listTeamMembers",
      summary = "List team members matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of team members.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = TeamMembersCursoredPageDto.class)))
  public @NotNull CursoredPageDto<@Valid TeamMemberDto> listTeamMembers(
      @Valid @BeanParam TeamMemberListRequest request) {
    final TeamMemberListQuery query = requestMapper.toListQuery(request);
    final TeamMemberListQuery authorizedQuery = authzService.authorizeTeamMemberListQuery(query);
    return teamMemberService.listTeamMembers(authorizedQuery);
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getTeamMember", summary = "Fetch a team member by id.")
  public @NotNull @Valid TeamMemberResponse getTeamMember(
      @NotNull @Valid TeamMemberFetchRequest request) {
    final TeamMemberFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final TeamMemberFetchQuery authorizedQuery = authzService.authorizeTeamMemberFetchQuery(query);
    final TeamMemberDto teamMember = teamMemberService.getTeamMember(authorizedQuery);
    return toResponse(teamMember, authorizedQuery.fetchOptions());
  }

  @PATCH
  @Path("{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateTeamMember", summary = "Update a team member by id.")
  @RequestBody(content = @Content(schema = @Schema(implementation = Object.class)))
  public @NotNull @Valid TeamMemberResponse updateTeamMember(
      @Valid @BeanParam TeamMemberFetchRequest request,
      @Schema(name = "Patch to apply to the team member.", required = true)
          @NotNull(message = "{patch.body.required}")
          JsonNode patch) {
    final TeamMemberFetchQuery query = requestMapper.toFetchQuery(request.teamMemberId());
    final TeamMemberDto existingTeamMember = teamMemberService.getTeamMember(query);
    final TeamMemberUpdateCommand updateCmd =
        requestMapper.toUpdateCommand(existingTeamMember, patch);
    final UserIdExt subjectId = authzService.authorizeTeamMemberUpdate(query.teamMemberId());
    final TeamMemberFetchOptions fetchOptions =
        requestMapper.toFetchOptions(request.fetchOptions(), subjectId);

    final TeamMemberDto updatedTeamMember =
        teamMemberService.updateTeamMember(updateCmd, fetchOptions);

    return toResponse(updatedTeamMember, fetchOptions);
  }

  @DELETE
  @Path("{id}")
  @Operation(operationId = "deleteTeamMember", summary = "Delete a team member by id.")
  public void deleteTeamMember(@PathParam("id") String teamMemberIdString) {
    final TeamMemberIdExt teamMemberId =
        idMapper.toDomainThrowingOnInvalid(
            teamMemberIdString, TeamMemberIdExt::of, TeamMemberException::ofNotFound);
    authzService.authorizeTeamMemberTombstoning(teamMemberId);
    teamMemberService.tombstoneTeamMember(teamMemberId);
  }

  private @Nonnull TeamMemberResponse toResponse(
      @Nonnull TeamMemberDto teamMember, @Nonnull TeamMemberFetchOptions fetchOptions) {
    return new TeamMemberResponse(
        teamMember,
        fetchOptions.fieldsToInclude().contains(TeamMemberFetchOptionalField.CAPABILITIES)
            ? capabilitiesFactory.constructTeamMemberCapabilities(teamMember)
            : null);
  }
}
