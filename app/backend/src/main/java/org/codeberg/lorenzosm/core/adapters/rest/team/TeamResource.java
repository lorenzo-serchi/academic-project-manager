/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.team;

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
import org.codeberg.lorenzosm.core.adapters.rest.team.dto.CreateTeamRequest;
import org.codeberg.lorenzosm.core.adapters.rest.team.dto.GetTeamRequest;
import org.codeberg.lorenzosm.core.adapters.rest.team.dto.ListTeamsRequest;
import org.codeberg.lorenzosm.core.application.dto.team.in.CreateTeamCommand;
import org.codeberg.lorenzosm.core.application.dto.team.in.GetTeamQuery;
import org.codeberg.lorenzosm.core.application.dto.team.in.TeamCursor;
import org.codeberg.lorenzosm.core.application.dto.team.in.UpdateTeamCommand;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamDto;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamSummaryDto;
import org.codeberg.lorenzosm.core.application.services.team.TeamService;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/teams")
@Tag(name = "teams")
// FIXME: [portability] use a framework-independent solution
@RateLimited(bucket = "group1")
public class TeamResource {

  private final TeamService teamService;
  private final TeamAuthorizationService authorizationService;
  private final TeamRequestMapper requestMapper;
  private final LoggedUser subject;

  @Inject
  TeamResource(
      @Nonnull TeamService teamService,
      @Nonnull TeamAuthorizationService authorizationService,
      @Nonnull TeamRequestMapper requestMapper,
      @Nonnull LoggedUser subject) {
    this.teamService = teamService;
    this.authorizationService = authorizationService;
    this.requestMapper = requestMapper;
    this.subject = subject;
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
              schema = @Schema(implementation = TeamDto.class)))
  public Response createTeam(@Valid CreateTeamRequest request) {
    final UserId subjectId = authorizationService.authorizeCreate();

    final CreateTeamCommand command = requestMapper.toCommand(request, subjectId);

    final TeamDto team = teamService.createTeam(command);

    final URI location =
        UriBuilder.fromResource(TeamResource.class)
            .path(TeamResource.class, "getTeam")
            .resolveTemplate("id", team.getId())
            .build();

    return Response.created(location).entity(team).build();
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
  public CursoredPageDto<TeamSummaryDto> listSpaces(@Valid @BeanParam ListTeamsRequest request) {
    final Query<Team, TeamCursor> query = requestMapper.toQuery(request, subject.getId());

    if (query == null) {
      return CursoredPageDto.emptyPage();
    }

    final Query<Team, TeamCursor> authorizedQuery = authorizationService.authorizeList(query);

    return teamService.listTeams(authorizedQuery);
  }

  @GET
  @Path("/{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getTeam", summary = "Retrieve a team by id.")
  public TeamDto getTeam(@Valid @BeanParam GetTeamRequest request) {
    final GetTeamQuery query = requestMapper.toQuery(request);

    final GetTeamQuery authorizedQuery = authorizationService.authorizeGet(query);

    return teamService.getTeam(authorizedQuery);
  }

  // TODO: use JSON-P instead of com.github.fge.jsonpatch.JsonMergePatch
  @PATCH
  @Path("/{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateTeam", summary = "Update a team by id.")
  public TeamDto updateTeam(
      @PathParam("id")
      @Parameter(description = "Identifier of the team.", required = true)
      @NotBlank(message = "{team.update.team_id.blank}")
      @Nonnull String teamId,

      @Schema(description = "Patch to apply.", required = true)
      @NotNull(message = "{common.patch.body.required}")
      @Nonnull JsonMergePatch jsonMergePatch) {
    final TeamDto team = getTeam(new GetTeamRequest(teamId));
    final UpdateTeamCommand update = requestMapper.toCommand(team, jsonMergePatch);

    authorizationService.authorizeUpdate(team, update);

    return teamService.updateTeam(update);
  }

  @Schema(
      name = "TeamsPage",
      description =
          "A cursored page of teams. More teams may be fetched via cursor-based pagination.")
  abstract static class TeamsCursoredPageDto extends CursoredPageDto<TeamSummaryDto> {}
}
