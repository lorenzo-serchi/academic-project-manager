/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment;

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
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.command.AdvisorAssignmentRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query.AssignmentFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query.AssignmentFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query.AssignmentFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.in.query.AssignmentListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.out.AssignmentResponse;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.command.AdvisorAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.command.AssignmentUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.in.query.AssignmentListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.assignment.out.AssignmentsCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.AssignmentService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("assignments")
@Tag(name = "assignments")
// TODO [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
public class AssignmentResource {

  private final AssignmentRequestMapper requestMapper;
  private final AssignmentAuthorizationService authzService;
  private final AssignmentService assignmentService;
  private final AssignmentCapabilitiesFactory capabilitiesFactory;
  private final UserIdentity subject;
  private final IdMapper idMapper;

  @Inject
  public AssignmentResource(
      @Nonnull AssignmentRequestMapper requestMapper,
      @Nonnull AssignmentAuthorizationService authzService,
      @Nonnull AssignmentService assignmentService,
      @Nonnull AssignmentCapabilitiesFactory capabilitiesFactory,
      @Nonnull UserIdentity subject,
      @Nonnull IdMapper idMapper) {
    this.requestMapper = requestMapper;
    this.authzService = authzService;
    this.assignmentService = assignmentService;
    this.capabilitiesFactory = capabilitiesFactory;
    this.subject = subject;
    this.idMapper = idMapper;
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "listAssignments",
      description = "List assignments matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of assignments.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = AssignmentsCursoredPageDto.class)))
  public @NotNull CursoredPageDto<@Valid AssignmentDto> listAssignments(
      @Valid @BeanParam AssignmentListRequest request) {
    final AssignmentListQuery query = requestMapper.toListQuery(request);
    final AssignmentListQuery authorizedQuery = authzService.authorizeAssignmentListQuery(query);
    return assignmentService.listAssignments(authorizedQuery);
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getAssignment", description = "Fetch an assignment by id.")
  public @NotNull @Valid AssignmentResponse getAssignment(
      @Valid @BeanParam AssignmentFetchRequest request) {
    final AssignmentFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final AssignmentFetchQuery authorizedQuery = authzService.authorizeAssignmentFetchQuery(query);
    final AssignmentDto assignment = assignmentService.getAssignment(authorizedQuery);
    return toResponse(assignment, request.fetchOptions());
  }

  @PATCH
  @Path("{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateAssignment", summary = "Update an assignment by id.")
  @RequestBody(
      content =
          @Content(
              schema = @Schema(description = "Patch to apply to the assignment.", required = true)))
  public @NotNull @Valid AssignmentResponse updateAssignment(
      @Valid @BeanParam AssignmentFetchRequest request,
      @NotNull(message = "{common.patch.body.required}") JsonNode patch) {
    final AssignmentFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final AssignmentDto existingAssignment = this.assignmentService.getAssignment(query);
    final AssignmentUpdateCommand update = requestMapper.toUpdateCommand(existingAssignment, patch);
    final UserIdExt subjectId = authzService.authorizeAssignmentUpdate(existingAssignment);
    final AssignmentFetchOptions fetchOptions =
        requestMapper.toFetchOptions(request.fetchOptions(), subjectId);

    final AssignmentDto updatedAssignment =
        assignmentService.updateAssignment(update, fetchOptions);

    return toResponse(updatedAssignment, request.fetchOptions());
  }

  @DELETE
  @Path("{id}")
  @Operation(operationId = "deleteAssignment", summary = "Delete an assignment by id.")
  public void deleteAssignment(
      @PathParam("id") @Parameter(description = "Identifier of the assignment.", required = true)
          String assignmentIdString) {
    final AssignmentIdExt assignmentId =
        idMapper.toDomainThrowingOnInvalid(
            assignmentIdString, AssignmentIdExt::of, AssignmentException::ofNotFound);
    authzService.authorizeAssignmentTomstoning(assignmentId);
    assignmentService.tombstoneAssignment(assignmentId);
  }

  @POST
  @Path("{id}/advisors")
  @Consumes(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "addAdvisorToAssignment",
      description = "Add an advisor to an assignment.")
  public void addAdvisorToAssignment(
      @PathParam("id") @Parameter(description = "Identifier of the assignment.", required = true)
          String assignmentId,
      @NotNull @Valid AdvisorAssignmentRequest request) {
    final AdvisorAssignmentCommand command =
        requestMapper.toAdvisorAssignmentCommand(assignmentId, request.advisorId());
    authzService.authorizeAdvisorAssignment(command);
    assignmentService.addAdvisorToAssignment(command);
  }

  @DELETE
  @Path("{assignmentId}/advisors/{advisorId}")
  @Consumes(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "removeAdvisorFromAssignment",
      description = "Remove an advisor from an assignment.")
  public void removeAdvisorFromAssignment(
      @PathParam("assignmentId")
          @Parameter(description = "Identifier of the assignment.", required = true)
          String assignmentId,
      @PathParam("advisorId")
          @Parameter(
              description = "Identifier of the advisor to remove from the assignment.",
              required = true)
          String advisorId) {
    final AdvisorAssignmentCommand command =
        requestMapper.toAdvisorAssignmentCommand(assignmentId, advisorId);
    authzService.authorizeAdvisorAssignment(command);
    assignmentService.removeAdvisorFromAssignment(command);
  }

  private @Nonnull AssignmentResponse toResponse(
      @Nonnull AssignmentDto assignment, @Nonnull AssignmentFetchOptionsDto fetchOptions) {
    return new AssignmentResponse(
        assignment,
        fetchOptions.fieldsToInclude().contains(AssignmentFetchOptionalFieldDto.CAPABILITIES)
            ? capabilitiesFactory.constructAssignmentCapabilities(assignment)
            : null);
  }
}
