/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.inbox;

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
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.application.mappers.IdMapper;
import org.codeberg.lorenzosm.core.adapters.rest.inbox.dto.ListUpdatesRequest;
import org.codeberg.lorenzosm.core.application.dto.inbox.in.GetUpdateQuery;
import org.codeberg.lorenzosm.core.application.dto.inbox.out.InboxDto;
import org.codeberg.lorenzosm.core.application.dto.update.in.ChangeUpdateCommand;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateCursor;
import org.codeberg.lorenzosm.core.application.dto.update.out.UpdateDto;
import org.codeberg.lorenzosm.core.application.services.inbox.InboxService;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update;
import org.codeberg.lorenzosm.core.domain.model.inbox.UpdateId;
import org.codeberg.lorenzosm.core.domain.model.inbox.exceptions.UpdateNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/inbox")
@Tag(name = "inbox")
// FIXME: [portability] use a framework-independent solution
@RateLimited(bucket = "group1")
public class InboxResource {

  private final InboxRequestMapper requestMapper;
  private final InboxAuthorizationService authorizationService;
  private final InboxService inboxService;
  private final IdMapper idMapper;

  @Inject
  InboxResource(
      @Nonnull InboxRequestMapper requestMapper,
      @Nonnull InboxAuthorizationService authorizationService,
      @Nonnull InboxService inboxService,
      @Nonnull IdMapper idMapper) {
    this.requestMapper = requestMapper;
    this.authorizationService = authorizationService;
    this.inboxService = inboxService;
    this.idMapper = idMapper;
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getInbox", description = "Retrieve the authenticated user's inbox.")
  public InboxDto getInbox() {
    final UserId subjectId = authorizationService.authorizeGetUpdates();
    return inboxService.getInbox(subjectId);
  }

  @GET
  @Path("/updates")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "getUpdates",
      description = "Retrieve updates in the authenticated user's inbox.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of updates.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = UpdatesCursoredPageDto.class)))
  public CursoredPageDto<UpdateDto> getUpdates(@Valid @BeanParam ListUpdatesRequest request) {
    final UserId subjectId = authorizationService.authorizeGetUpdates();
    final Query<Update, UpdateCursor> query = requestMapper.toQuery(request, subjectId);
    return inboxService.listUpdates(query);
  }

  @PATCH
  @Path("/updates/{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "changeUpdate", summary = "Change an 'update' by id.")
  public UpdateDto changeUpdate(
      @PathParam("id")
          @Parameter(description = "Identifier of the update.", required = true)
          @NotBlank(message = "{update.update_id.blank}")
          @Nonnull
          String updateIdString,
      @Schema(description = "Patch to apply.", required = true)
          @NotNull(message = "{common.patch.body.required}")
          @Nonnull
          JsonMergePatch jsonMergePatch) {
    final UpdateId updateId =
        idMapper.toDomainThrowingOnInvalid(
            updateIdString, UpdateId::of, UpdateNotFoundException::new);
    final UserId userId = authorizationService.authorizeChangeUpdate();
    final UpdateDto update = inboxService.getUpdate(new GetUpdateQuery(updateId, userId));
    final ChangeUpdateCommand command = requestMapper.toCommand(update, userId, jsonMergePatch);

    return inboxService.changeUpdate(command);
  }

  @Schema(
      name = "UpdatesPage",
      description =
          "A cursored page of updates. More updates may be fetched via cursor-based pagination.")
  abstract static class UpdatesCursoredPageDto extends CursoredPageDto<UpdateDto> {}
}
