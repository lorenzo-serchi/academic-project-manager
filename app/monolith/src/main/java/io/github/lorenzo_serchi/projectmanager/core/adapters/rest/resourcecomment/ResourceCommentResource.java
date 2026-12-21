/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment;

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
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.in.command.ResourceCommentCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.in.query.ResourceCommentFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.in.query.ResourceCommentFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.in.query.ResourceCommentListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.out.ResourceCommentResponse;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.command.ResourceCommentCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.command.ResourceCommentUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.out.ResourceCommentDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.out.ResourceCommentsCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.ResourceCommentService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("resource-comments")
@Tag(name = "resource-comments")
// TODO: [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
public class ResourceCommentResource {

  private final ResourceCommentService resourceCommentService;
  private final ResourceCommentAuthorizationService authzService;
  private final ResourceCommentRequestMapper requestMapper;
  private final ResourceCommentCapabilitiesFactory capabilitiesFactory;
  private final UserIdentity subject;
  private final IdMapper idMapper;

  @Inject
  public ResourceCommentResource(
      @Nonnull ResourceCommentService resourceCommentService,
      @Nonnull ResourceCommentAuthorizationService authzService,
      @Nonnull ResourceCommentRequestMapper requestMapper,
      @Nonnull ResourceCommentCapabilitiesFactory capabilitiesFactory,
      @Nonnull UserIdentity subject,
      @Nonnull IdMapper idMapper) {
    this.resourceCommentService = resourceCommentService;
    this.authzService = authzService;
    this.requestMapper = requestMapper;
    this.capabilitiesFactory = capabilitiesFactory;
    this.subject = subject;
    this.idMapper = idMapper;
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createComment", summary = "Add a comment to a resource.")
  @APIResponse(
      responseCode = "201",
      description = "The created comment.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ResourceCommentResponse.class)))
  public Response createComment(
      @NotNull @Valid ResourceCommentCreationRequest request,
      @Valid @BeanParam ResourceCommentFetchOptionsDto fetchOptionsDto) {
    final UserIdExt creatorUserId = authzService.authorizeCommentCreation();
    final ResourceCommentCreationCommand creationCmd =
        requestMapper.toCreationCommand(request, creatorUserId);
    final ResourceCommentFetchOptions fetchOptions =
        requestMapper.toFetchOptions(fetchOptionsDto, creatorUserId);

    final ResourceCommentDto comment =
        resourceCommentService.createComment(creationCmd, fetchOptions);

    final ResourceCommentResponse resourceCommentResponse = toResponse(comment, fetchOptions);
    final URI location =
        UriBuilder.fromResource(ResourceCommentResource.class)
            .path(ResourceCommentResource.class, "getComment")
            .resolveTemplate("id", comment.id())
            .build();
    return Response.created(location).entity(resourceCommentResponse).build();
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "listComments",
      summary = "List resource comments matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of comments.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ResourceCommentsCursoredPageDto.class)))
  public @NotNull CursoredPageDto<@Valid ResourceCommentDto> listComments(
      @Valid @BeanParam ResourceCommentListRequest request) {
    final ResourceCommentListQuery query = requestMapper.toListQuery(request);
    final ResourceCommentListQuery authorizedQuery = authzService.authorizeCommentListQuery(query);
    return resourceCommentService.listComments(authorizedQuery);
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getComment", summary = "Fetch a resource comment by id.")
  public @NotNull @Valid ResourceCommentResponse getComment(
      @Valid @BeanParam ResourceCommentFetchRequest request) {
    final ResourceCommentFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final ResourceCommentFetchQuery authorizedQuery =
        authzService.authorizeCommentFetchQuery(query);
    final ResourceCommentDto comment = resourceCommentService.getComment(authorizedQuery);
    return toResponse(comment, authorizedQuery.fetchOptions());
  }

  @PATCH
  @Path("{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateComment", summary = "Update a resource comment by id.")
  @RequestBody(
      content =
          @Content(
              schema =
                  @Schema(
                      description = "Patch to apply to the resource comment.",
                      required = true)))
  public @NotNull @Valid ResourceCommentResponse updateComment(
      @Valid @BeanParam ResourceCommentFetchRequest request,
      @NotNull(message = "{common.patch.body.required}") JsonNode patch) {
    final ResourceCommentFetchQuery query = requestMapper.toFetchQuery(request.commentId());
    final ResourceCommentDto existingComment = resourceCommentService.getComment(query);
    final UserIdExt subjectId = authzService.authorizeCommentUpdate(existingComment);
    final ResourceCommentUpdateCommand updateCmd =
        requestMapper.toUpdateCommand(existingComment, patch);
    final ResourceCommentFetchOptions fetchOptions =
        requestMapper.toFetchOptions(request.fetchOptions(), subjectId);

    final ResourceCommentDto updatedComment =
        resourceCommentService.updateComment(updateCmd, fetchOptions);

    return toResponse(updatedComment, fetchOptions);
  }

  @DELETE
  @Path("{id}")
  @Operation(operationId = "deleteComment", summary = "Delete a resource comment by id.")
  public void deleteComment(@PathParam("id") @Nonnull String commentIdString) {
    final ResourceCommentIdExt commentId =
        idMapper.toDomainThrowingOnInvalid(
            commentIdString, ResourceCommentIdExt::of, ResourceCommentException::ofNotFound);
    authzService.authorizeCommentTombstoning(commentId);
    resourceCommentService.tombstoneComment(commentId);
  }

  private @Nonnull ResourceCommentResponse toResponse(
      @Nonnull ResourceCommentDto comment, @Nonnull ResourceCommentFetchOptions fetchOptions) {
    return new ResourceCommentResponse(
        comment,
        fetchOptions.fieldsToInclude().contains(ResourceCommentFetchOptionalField.CAPABILITIES)
            ? capabilitiesFactory.constructResourceCommentCapabilities(comment)
            : null);
  }
}
