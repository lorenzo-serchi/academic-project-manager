/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.inbox;

import com.fasterxml.jackson.databind.JsonNode;
import io.quarkiverse.bucket4j.runtime.RateLimited;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.inbox.dto.InboxEntryListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.inbox.dto.InboxFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.inbox.dto.InboxFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxEntryFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxEntryListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.out.InboxDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.out.InboxEntriesCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.in.InboxEntryUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.out.InboxEntryDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.InboxService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("inbox")
@Tag(name = "inbox")
// TODO [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
public class InboxResource {

  private final InboxRequestMapper requestMapper;
  private final InboxAuthorizationService authzService;
  private final InboxService inboxService;

  @Inject
  public InboxResource(
      @Nonnull InboxRequestMapper requestMapper,
      @Nonnull InboxAuthorizationService authzService,
      @Nonnull InboxService inboxService) {
    this.requestMapper = requestMapper;
    this.authzService = authzService;
    this.inboxService = inboxService;
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getInbox", description = "Retrieve the authenticated user's inbox.")
  public @NotNull @Valid InboxDto getInbox(@Valid @BeanParam InboxFetchRequest request) {
    final UserIdExt subjectId = authzService.authorizeInboxFetchQuery();
    final InboxFetchQuery query = requestMapper.toFetchQuery(request, subjectId);
    return inboxService.getInbox(query);
  }

  @PATCH
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateInbox", summary = "Update the authenticated user's inbox.")
  @RequestBody(
      content =
          @Content(schema = @Schema(description = "Patch to apply to the inbox.", required = true)))
  public @NotNull @Valid InboxDto updateInbox(
      @Valid @BeanParam InboxFetchOptionsDto fetchOptionsDto,
      @NotNull(message = "{common.patch.body.required}") JsonNode patch) {
    final UserIdExt subjectId = authzService.assertAuthenticated();
    final InboxFetchQuery query = requestMapper.toFetchQuery(subjectId);
    final InboxDto existingInbox = inboxService.getInbox(query);
    final InboxUpdateCommand updateCmd =
        requestMapper.toUpdateCommand(existingInbox, subjectId, patch);
    final InboxUpdateCommand authorizedUpdateCmd = authzService.authorizeInboxWrite(updateCmd);
    final InboxFetchOptions fetchOptions = requestMapper.toFetchOptions(fetchOptionsDto);
    return inboxService.updateInbox(authorizedUpdateCmd, fetchOptions);
  }

  @GET
  @Path("inbox-entries")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "getInboxEntries",
      description = "Retrieve entries in the authenticated user's inbox.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of inbox entries.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = InboxEntriesCursoredPageDto.class)))
  public @NotNull CursoredPageDto<@NotNull InboxEntryDto> listInboxEntries(
      @Valid @BeanParam InboxEntryListRequest request) {
    final UserIdExt subjectId = authzService.authorizeInboxEntryListQuery();
    final InboxEntryListQuery query = requestMapper.toListQuery(request, subjectId);
    return inboxService.listInboxEntries(query);
  }

  @PATCH
  @Path("inbox-entries/{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "updateInboxEntry",
      summary = "Change an inbox entry in the authenticated user's inbox.")
  @RequestBody(
      content =
          @Content(
              schema =
                  @Schema(description = "Patch to apply to the inbox entry.", required = true)))
  public @NotNull @Valid InboxEntryDto updateInboxEntry(
      @PathParam("id")
          @Parameter(description = "Identifier of the update the entry is of.", required = true)
          String updateIdString,
      @NotNull(message = "{common.patch.body.required}") JsonNode patch) {
    final UserIdExt subjectId = authzService.authorizeInboxEntryUpdate();
    final InboxEntryFetchQuery query =
        requestMapper.toInboxEntryFetchQuery(updateIdString, subjectId);
    final InboxEntryDto existingEntry = inboxService.getInboxEntry(query);
    final InboxEntryUpdateCommand updateCmd =
        requestMapper.toUpdateCommand(existingEntry, subjectId, patch);
    return inboxService.updateInboxEntry(updateCmd);
  }
}
