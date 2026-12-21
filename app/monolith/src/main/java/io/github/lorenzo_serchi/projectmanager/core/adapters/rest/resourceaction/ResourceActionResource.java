/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourceaction;

import io.quarkiverse.bucket4j.runtime.RateLimited;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourceaction.dto.ResourceActionListRequest;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.out.ResourceActionDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourceaction.out.ResourceActionsCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.ResourceActionService;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("resource-actions")
@Tag(name = "resource-actions")
// TODO [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
// FIXME [readability] find a better name
public class ResourceActionResource {

  private final ResourceActionRequestMapper requestMapper;
  private final ResourceActionAuthorizationService authorizationService;
  private final ResourceActionService actionService;

  @Inject
  public ResourceActionResource(
      @Nonnull ResourceActionRequestMapper requestMapper,
      @Nonnull ResourceActionAuthorizationService authorizationService,
      @Nonnull ResourceActionService actionService) {
    this.requestMapper = requestMapper;
    this.authorizationService = authorizationService;
    this.actionService = actionService;
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "listResourceActions",
      description = "List resource actions matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of resource actions.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ResourceActionsCursoredPageDto.class)))
  public @NotNull CursoredPageDto<@Valid ResourceActionDto> listActions(
      @Valid @BeanParam ResourceActionListRequest request) {
    final ResourceActionListQuery query = requestMapper.toListQuery(request);
    final ResourceActionListQuery authorizedQuery =
        authorizationService.authorizeResourceActionListQuery(query);
    return actionService.listResourceActions(authorizedQuery);
  }
}
