/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.announcement;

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
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.adapters.rest.announcement.dto.CreateAnnouncementRequest;
import org.codeberg.lorenzosm.core.adapters.rest.announcement.dto.GetAnnouncementRequest;
import org.codeberg.lorenzosm.core.adapters.rest.announcement.dto.ListAnnouncementsRequest;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.AnnouncementCursor;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.CreateAnnouncementCommand;
import org.codeberg.lorenzosm.core.application.dto.announcement.in.GetAnnouncementQuery;
import org.codeberg.lorenzosm.core.application.dto.announcement.out.AnnouncementDto;
import org.codeberg.lorenzosm.core.application.services.announcement.AnnouncementService;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/announcements")
@Tag(name = "announcements")
// FIXME: [portability] use a framework-independent solution
@RateLimited(bucket = "group1")
public class AnnouncementResource {

  private final AnnouncementAuthorizationService authorizationService;
  private final AnnouncementRequestMapper requestMapper;
  private final AnnouncementService announcementService;

  @Inject
  AnnouncementResource(
      @Nonnull AnnouncementAuthorizationService authorizationService,
      @Nonnull AnnouncementRequestMapper requestMapper,
      @Nonnull AnnouncementService announcementService) {
    this.authorizationService = authorizationService;
    this.requestMapper = requestMapper;
    this.announcementService = announcementService;
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createAnnouncement", summary = "Create an announcement in a space.")
  @APIResponse(
      responseCode = "201",
      description = "The created announcement.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = AnnouncementDto.class)))
  public Response createAnnouncement(@Valid CreateAnnouncementRequest creationRequest) {
    final CreateAnnouncementCommand creationCommand = requestMapper.toCommand(creationRequest);

    authorizationService.authorizeCreate(creationCommand);

    final AnnouncementDto announcement = announcementService.createAnnouncement(creationCommand);

    final URI location =
        UriBuilder.fromResource(AnnouncementResource.class)
            .path(AnnouncementResource.class, "getAnnouncement")
            .resolveTemplate("id", announcement.getId())
            .build();

    return Response.created(location).entity(announcement).build();
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getAnnouncement", summary = "Retrieve an announcement by id.")
  public AnnouncementDto getAnnouncement(@Valid @BeanParam GetAnnouncementRequest request) {
    final GetAnnouncementQuery query = requestMapper.toQuery(request);

    final GetAnnouncementQuery authorizedQuery = authorizationService.authorizeGet(query);

    return announcementService.getAnnouncement(authorizedQuery);
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "listAnnouncements",
      summary = "List announcements matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of announcements.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = AnnouncementsCursoredPageDto.class)))
  public CursoredPageDto<AnnouncementDto> listAnnouncements(
      @Valid @BeanParam ListAnnouncementsRequest request) {
    final Query<Announcement, AnnouncementCursor> query = requestMapper.toQuery(request);

    final Query<Announcement, AnnouncementCursor> authorizedQuery =
        authorizationService.authorizeList(query);

    return announcementService.listAnnouncements(authorizedQuery);
  }

  @Schema(
      name = "AnnouncementsPage",
      description =
          "A cursored page of announcements. More announcements may be fetched via cursor-based pagination.")
  abstract static class AnnouncementsCursoredPageDto extends CursoredPageDto<AnnouncementDto> {}
}
