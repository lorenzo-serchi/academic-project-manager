/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team;

import static io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto.emptyPage;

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
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team.dto.in.command.TeamCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team.dto.in.query.TeamFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team.dto.in.query.TeamFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team.dto.in.query.TeamListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.team.dto.out.TeamResponse;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.in.TeamUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.out.TeamDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.team.out.TeamsCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.TeamService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.TeamIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("teams")
@Tag(name = "teams")
// TODO [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
public class TeamResource {

  private final TeamService teamService;
  private final TeamAuthorizationService authzService;
  private final TeamRequestMapper requestMapper;
  private final TeamCapabilitiesFactory capabilitiesFactory;
  private final UserIdentity subject;
  private final IdMapper idMapper;

  @Inject
  public TeamResource(
      @Nonnull TeamService teamService,
      @Nonnull TeamAuthorizationService authzService,
      @Nonnull TeamRequestMapper requestMapper,
      @Nonnull TeamCapabilitiesFactory capabilitiesFactory,
      @Nonnull UserIdentity subject,
      @Nonnull IdMapper idMapper) {
    this.teamService = teamService;
    this.authzService = authzService;
    this.requestMapper = requestMapper;
    this.capabilitiesFactory = capabilitiesFactory;
    this.subject = subject;
    this.idMapper = idMapper;
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createTeam", summary = "Create a team in a space.")
  @APIResponse(
      responseCode = "201",
      description = "The created team.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = TeamResponse.class)))
  public Response createTeam(
      @NotNull @Valid TeamCreationRequest request,
      @Valid @BeanParam TeamFetchOptionsDto fetchOptionsDto) {
    final UserIdExt creatorUserId = authzService.authorizeTeamCreation();
    final TeamCreationCommand command = requestMapper.toCreationCommand(request, creatorUserId);
    final TeamFetchOptions fetchOptions =
        requestMapper.toFetchOptions(fetchOptionsDto, creatorUserId);

    final TeamDto team = teamService.createTeam(command, fetchOptions);

    final TeamResponse teamResponse = toResponse(team, fetchOptions);
    final URI location =
        UriBuilder.fromResource(TeamResource.class)
            .path(TeamResource.class, "getTeam")
            .resolveTemplate("id", team.id())
            .build();
    return Response.created(location).entity(teamResponse).build();
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "listTeams", summary = "List teams matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of teams.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = TeamsCursoredPageDto.class)))
  public @NotNull CursoredPageDto<@NotNull TeamDto> listTeams(
      @Valid @BeanParam TeamListRequest request) {
    return requestMapper
        .toListQuery(request, subject.getId())
        .map(
            query -> {
              final TeamListQuery authorizedQuery = authzService.authorizeTeamListQuery(query);
              return teamService.listTeams(authorizedQuery);
            })
        .orElse(emptyPage());
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getTeam", summary = "Fetch a team by id.")
  public @NotNull @Valid TeamResponse getTeam(@Valid @BeanParam TeamFetchRequest request) {
    final TeamFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final TeamFetchQuery authorizedQuery = authzService.authorizeTeamFetchQuery(query);
    final TeamDto team = teamService.getTeam(authorizedQuery);
    return toResponse(team, authorizedQuery.fetchOptions());
  }

  @PATCH
  @Path("{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateTeam", summary = "Update a team by id.")
  @RequestBody(
      content =
          @Content(schema = @Schema(description = "Patch to apply to the team.", required = true)))
  public TeamResponse updateTeam(
      @Valid @BeanParam TeamFetchRequest request,
      @NotNull(message = "{common.patch.body.required}") JsonNode patch) {
    final TeamFetchQuery query = requestMapper.toFetchQuery(request.teamId());
    final TeamDto existingTeam = teamService.getTeam(query);
    final TeamUpdateCommand updateCmd = requestMapper.toUpdateCommand(existingTeam, patch);
    final UserIdExt subjectId = authzService.authorizeTeamUpdate(existingTeam, updateCmd);
    // FIXME [api] the fetch options NEED to include the potentially optional field that is being
    //  set with the patch (obv, if its set to null -> don't include - per RFC) (do everywhere)
    // FIXME [security] the fetch options must pass through the authorization service (to filter out
    //  unauthorized fields)
    final TeamFetchOptions fetchOptions =
        requestMapper.toFetchOptions(request.fetchOptions(), subjectId);

    final TeamDto updatedTeam = teamService.updateTeam(updateCmd, fetchOptions);

    return toResponse(updatedTeam, fetchOptions);
  }

  @DELETE
  @Path("{id}")
  @Operation(operationId = "deleteTeam", summary = "Delete a team by id.")
  public void deleteTask(@PathParam("id") String teamIdString) {
    final TeamIdExt teamId =
        idMapper.toDomainThrowingOnInvalid(teamIdString, TeamIdExt::of, TeamException::ofNotFound);
    authzService.authorizeTeamTombstoning(teamId);
    teamService.tombstoneTeam(teamId);
  }

  // TODO [api] [feature] DELETE teams/{id}

  private @Nonnull TeamResponse toResponse(
      @Nonnull TeamDto team, @Nonnull TeamFetchOptions fetchOptions) {
    return new TeamResponse(
        team,
        fetchOptions.fieldsToInclude().contains(TeamFetchOptionalField.CAPABILITIES)
            ? capabilitiesFactory.constructTeamCapabilities(team)
            : null);
  }
}
