/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.inbox;

import io.quarkiverse.bucket4j.runtime.RateLimited;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.adapters.rest.inbox.dto.ListUpdatesRequest;
import org.codeberg.lorenzosm.core.application.dto.inbox.out.InboxDto;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateCursor;
import org.codeberg.lorenzosm.core.application.dto.update.out.UpdateDto;
import org.codeberg.lorenzosm.core.application.services.inbox.InboxService;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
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

  @Inject
  InboxResource(
      @Nonnull InboxRequestMapper requestMapper,
      @Nonnull InboxAuthorizationService authorizationService,
      @Nonnull InboxService inboxService) {
    this.requestMapper = requestMapper;
    this.authorizationService = authorizationService;
    this.inboxService = inboxService;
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

  @Schema(
      name = "UpdatesPage",
      description =
          "A cursored page of updates. More updates may be fetched via cursor-based pagination.")
  abstract static class UpdatesCursoredPageDto extends CursoredPageDto<UpdateDto> {}
}
