/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com> 
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignmentprogressreview;

import io.quarkiverse.bucket4j.runtime.RateLimited;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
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
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignmentprogressreview.dto.AssignmentProgressReviewCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignmentprogressreview.dto.AssignmentProgressReviewFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignmentprogressreview.in.command.AssignmentProgressReviewCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignmentprogressreview.in.query.AssignmentProgressReviewFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignmentprogressreview.out.AssignmentProgressReviewDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.AssignmentProgressReviewService;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("assignment-progress-reviews")
@Tag(name = "assignment-progress-reviews")
// TODO [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
public class AssignmentProgressReviewResource {

  private final AssignmentProgressReviewRequestMapper requestMapper;
  private final AssignmentProgressReviewAuthorizationService authzService;
  private final AssignmentProgressReviewService progressReviewService;

  @Inject
  AssignmentProgressReviewResource(
      @Nonnull AssignmentProgressReviewRequestMapper requestMapper,
      @Nonnull AssignmentProgressReviewAuthorizationService authzService,
      @Nonnull AssignmentProgressReviewService progressReviewService) {
    this.requestMapper = requestMapper;
    this.authzService = authzService;
    this.progressReviewService = progressReviewService;
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "createAssignmentProgressReview",
      summary = "Create a progress review for an assignment.")
  @APIResponse(
      responseCode = "201",
      description = "The created assignment progress review.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = AssignmentProgressReviewDto.class)))
  public Response createAssignmentProgressReview(
      @NotNull @Valid AssignmentProgressReviewCreationRequest creationRequest) {
    final AssignmentProgressReviewCreationCommand creationCmd =
        requestMapper.toCreationCommand(creationRequest);
    authzService.authorizeProgressReviewCreation(creationCmd.assignmentId());

    final AssignmentProgressReviewDto progressReview =
        progressReviewService.createAssignmentProgressReview(creationCmd);

    final URI location =
        UriBuilder.fromResource(AssignmentProgressReviewResource.class)
            .path(AssignmentProgressReviewResource.class, "getAssignmentProgressReview")
            .resolveTemplate("id", progressReview.id())
            .build();
    return Response.created(location).entity(progressReview).build();
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "getAssignmentProgressReview",
      summary = "Fetch an assignment progress review by id.")
  public @NotNull @Valid AssignmentProgressReviewDto getAssignmentProgressReview(
      @Valid @BeanParam AssignmentProgressReviewFetchRequest request) {
    final AssignmentProgressReviewFetchQuery query = requestMapper.toFetchQuery(request);
    final AssignmentProgressReviewFetchQuery authorizedQuery =
        authzService.authorizeProgressReviewFetchQuery(query);
    return progressReviewService.getProgressReview(authorizedQuery);
  }
}
