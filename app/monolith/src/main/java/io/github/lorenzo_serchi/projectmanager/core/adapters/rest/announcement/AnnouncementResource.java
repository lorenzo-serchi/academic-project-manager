/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement;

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
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.command.AnnouncementCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.query.AnnouncementFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.query.AnnouncementFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.in.query.AnnouncementListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.announcement.dto.out.AnnouncementResponse;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.command.AnnouncementCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.command.AnnouncementUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.out.AnnouncementDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.out.AnnouncementsCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.AnnouncementService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("announcements")
@Tag(name = "announcements")
// TODO: [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
public class AnnouncementResource {

  private final AnnouncementAuthorizationService authzService;
  private final AnnouncementRequestMapper requestMapper;
  private final AnnouncementService announcementService;
  private final AnnouncementCapabilitiesFactory capabilitiesFactory;
  private final UserIdentity subject;
  private final IdMapper idMapper;

  @Inject
  public AnnouncementResource(
      @Nonnull AnnouncementAuthorizationService authzService,
      @Nonnull AnnouncementRequestMapper requestMapper,
      @Nonnull AnnouncementService announcementService,
      @Nonnull AnnouncementCapabilitiesFactory capabilitiesFactory,
      @Nonnull UserIdentity subject,
      @Nonnull IdMapper idMapper) {
    this.authzService = authzService;
    this.requestMapper = requestMapper;
    this.announcementService = announcementService;
    this.capabilitiesFactory = capabilitiesFactory;
    this.subject = subject;
    this.idMapper = idMapper;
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
              schema = @Schema(implementation = AnnouncementResponse.class)))
  public Response createAnnouncement(
      @NotNull @Valid AnnouncementCreationRequest request,
      @Valid @BeanParam AnnouncementFetchOptionsDto fetchOptionsDto) {
    final AnnouncementCreationCommand creationCmd = requestMapper.toCreationCommand(request);
    final UserIdExt creatorUserId = authzService.authorizeAnnouncementCreation(creationCmd);
    final AnnouncementFetchOptions fetchOptions =
        requestMapper.toFetchOptions(fetchOptionsDto, creatorUserId);

    final AnnouncementDto announcement =
        announcementService.createAnnouncement(creationCmd, fetchOptions);

    final AnnouncementResponse announcementResponse = toResponse(announcement, fetchOptions);
    final URI location =
        UriBuilder.fromResource(AnnouncementResource.class)
            .path(AnnouncementResource.class, "getAnnouncement")
            .resolveTemplate("id", announcement.id())
            .build();
    return Response.created(location).entity(announcementResponse).build();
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
  public @NotNull CursoredPageDto<@Valid AnnouncementDto> listAnnouncements(
      @Valid @BeanParam AnnouncementListRequest request) {
    final AnnouncementListQuery query = requestMapper.toListQuery(request);
    final AnnouncementListQuery authorizedQuery =
        authzService.authorizeAnnouncementListQuery(query);
    return announcementService.listAnnouncements(authorizedQuery);
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getAnnouncement", summary = "Fetch an announcement by id.")
  public @NotNull @Valid AnnouncementResponse getAnnouncement(
      @Valid @BeanParam AnnouncementFetchRequest request) {
    final AnnouncementFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final AnnouncementFetchQuery authorizedQuery =
        authzService.authorizeAnnouncementFetchQuery(query);
    final AnnouncementDto announcement = announcementService.getAnnouncement(authorizedQuery);
    return toResponse(announcement, authorizedQuery.fetchOptions());
  }

  @PATCH
  @Path("{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateAnnouncement", summary = "Update an announcement by id.")
  @RequestBody(
      content =
          @Content(
              schema =
                  @Schema(description = "Patch to apply to the announcement.", required = true)))
  public @NotNull @Valid AnnouncementResponse updateAnnouncement(
      @Valid @BeanParam AnnouncementFetchRequest request,
      @NotNull(message = "{common.patch.body.required}") JsonNode patch) {
    final AnnouncementFetchQuery query = requestMapper.toFetchQuery(request.announcementId());
    final AnnouncementDto existingAnnouncement = announcementService.getAnnouncement(query);
    final AnnouncementUpdateCommand updateCmd =
        requestMapper.toUpdateCommand(existingAnnouncement, patch);
    final UserIdExt subjectId = authzService.authorizeAnnouncementUpdate(existingAnnouncement);
    // FIXME [api] the fetch options NEED to include the potentially optional field that is being
    //  set with the patch (obv, if its set to null -> don't include - per RFC) (do everywhere)
    // FIXME [security] the fetch options must pass through the authorization service (to filter out
    //  unauthorized fields)
    final AnnouncementFetchOptions fetchOptions =
        requestMapper.toFetchOptions(request.fetchOptions(), subjectId);

    final AnnouncementDto updatedAnnouncement =
        announcementService.updateAnnouncement(updateCmd, fetchOptions);

    return toResponse(updatedAnnouncement, fetchOptions);
  }

  @DELETE
  @Path("{id}")
  @Operation(operationId = "deleteAnnouncement", summary = "Delete an announcement by id.")
  public Response deleteAnnouncement(
      @PathParam("id") @Parameter(description = "Identifier of the announcement.", required = true)
          String announcementIdString) {
    final AnnouncementIdExt announcementId =
        idMapper.toDomainThrowingOnInvalid(
            announcementIdString, AnnouncementIdExt::of, AnnouncementException::ofNotFound);
    authzService.authorizeAnnouncementTombstoning(announcementId);
    announcementService.tombstoneAnnouncement(announcementId);
    return Response.accepted().build();
  }

  private @Nonnull AnnouncementResponse toResponse(
      @Nonnull AnnouncementDto announcement, @Nonnull AnnouncementFetchOptions fetchOptions) {
    return new AnnouncementResponse(
        announcement,
        fetchOptions.fieldsToInclude().contains(AnnouncementFetchOptionalField.CAPABILITIES)
            ? capabilitiesFactory.constructAnnouncementCapabilities(announcement)
            : null);
  }
}
