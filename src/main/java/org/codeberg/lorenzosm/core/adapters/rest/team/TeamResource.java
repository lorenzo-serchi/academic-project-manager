/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.team;

import io.quarkiverse.bucket4j.runtime.RateLimited;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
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
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.adapters.rest.team.dto.CreateTeamRequest;
import org.codeberg.lorenzosm.core.adapters.rest.team.dto.ListTeamsRequest;
import org.codeberg.lorenzosm.core.application.dto.team.in.CreateTeamCommand;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamDto;
import org.codeberg.lorenzosm.core.application.dto.team.out.TeamSummaryDto;
import org.codeberg.lorenzosm.core.application.services.team.TeamService;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.eclipse.microprofile.openapi.annotations.Operation;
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
      @Nonnull LoggedUser subject){
    this.teamService = teamService;
    this.authorizationService = authorizationService;
    this.requestMapper = requestMapper;
    this.subject = subject;
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createTeam", summary = "Create a team in a space.")
  public Response createTeam(@Valid CreateTeamRequest request) {
    final UserId subjectId = authorizationService.authorizeCreate();

    final CreateTeamCommand command = requestMapper.toCommand(request, subjectId);

    final TeamDto team = teamService.createTeam(command);

    final URI location =
        UriBuilder.fromResource(TeamResource.class)
            .path(TeamResource.class, "getTeam") // FIXME: this will crash, implement getTeam
            .resolveTemplate("id", team.getId())
            .build();

    return Response.created(location).entity(team).build();
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "listTeams", summary = "List teams matching specified filters.")
  public CursoredPageDto<TeamSummaryDto> listSpaces(@Valid @BeanParam ListTeamsRequest request) {
    final Query<Team> query = requestMapper.toQuery(request, subject.getId());

    if (query == null) {
      return CursoredPageDto.emptyPage();
    }

    final Query<Team> authorizedQuery = authorizationService.authorizeList(query);

    return teamService.listTeams(authorizedQuery);
  }
}
