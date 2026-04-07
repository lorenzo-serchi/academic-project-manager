/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.assignment;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.adapters.rest.assignment.dto.AddAdvisorToAssignmentRequest;
import org.codeberg.lorenzosm.core.adapters.rest.assignment.dto.GetAssignmentRequest;
import org.codeberg.lorenzosm.core.adapters.rest.assignment.dto.ListAssignmentsRequest;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AddAdvisorToAssignmentCommand;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.AssignmentCursor;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.GetAssignmentQuery;
import org.codeberg.lorenzosm.core.application.dto.assignment.in.UpdateAssignmentCommand;
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentDto;
import org.codeberg.lorenzosm.core.application.dto.assignment.out.AssignmentSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceMemberDto;
import org.codeberg.lorenzosm.core.application.services.assignment.AssignmentService;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/assignments")
@Tag(name = "assignments")
public class AssignmentResource {

  private final AssignmentRequestMapper requestMapper;
  private final AssignmentAuthorizationService authorizationService;
  private final AssignmentService assignmentService;

  @Inject
  AssignmentResource(
      @Nonnull AssignmentRequestMapper requestMapper,
      AssignmentAuthorizationService authorizationService,
      @Nonnull AssignmentService assignmentService) {
    this.requestMapper = requestMapper;
    this.authorizationService = authorizationService;
    this.assignmentService = assignmentService;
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
  public CursoredPageDto<AssignmentSummaryDto> listAssignments(
      @Valid @BeanParam ListAssignmentsRequest request) {
    final Query<Assignment, AssignmentCursor> query = requestMapper.toQuery(request);

    final Query<Assignment, AssignmentCursor> authorizedQuery =
        authorizationService.authorizeList(query);

    return assignmentService.listAssignments(authorizedQuery);
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getAssignment", description = "Fetch an assignment by id.")
  public AssignmentDto getAssignment(@Valid @BeanParam GetAssignmentRequest request) {
    final GetAssignmentQuery query = requestMapper.toQuery(request);

    final GetAssignmentQuery authorizedQuery = authorizationService.authorizeGet(query);

    return assignmentService.getAssignment(authorizedQuery);
  }

  @POST
  @Path("{id}/advisors")
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "addAdvisor", description = "Add an advisor to an assignment.")
  public Set<SpaceMemberDto> addAdvisor(
      @PathParam("id")
          @Parameter(description = "Identifier of the assignment.", required = true)
          @NotBlank(message = "{assignment.add_advisor.assignment_id.blank}")
          String assignmentId,
      @Valid AddAdvisorToAssignmentRequest request) {
    final AddAdvisorToAssignmentCommand command = requestMapper.toCommand(request, assignmentId);

    authorizationService.authorizeAddAdvisorToAssignment(command);

    return assignmentService.addAdvisorToAssignment(command);
  }

  // TODO: use JSON-P instead of com.github.fge.jsonpatch.JsonMergePatch
  @PATCH
  @Path("/{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateAssignment", summary = "Update an assignment by id.")
  public AssignmentDto updateAssignment(
      @PathParam("id")
      @Parameter(description = "Identifier of the assignment.", required = true)
      @NotBlank(message = "{assignment.update.space_id.blank}")
      @Nonnull String assignmentId,

      @Schema(description = "Patch to apply.", required = true)
      @NotNull(message = "{common.patch.body.required}")
      @Nonnull JsonMergePatch jsonMergePatch) {
    final AssignmentDto assignment = getAssignment(new GetAssignmentRequest(assignmentId));
    final UpdateAssignmentCommand update = requestMapper.toCommand(assignment, jsonMergePatch);

    authorizationService.authorizeUpdate(assignment);

    return assignmentService.updateAssignment(update);
  }

  @Schema(
      name = "AssignmentsPage",
      description =
          "A cursored page of assignments. More assignments may be fetched via cursor-based pagination.")
  abstract static class AssignmentsCursoredPageDto extends CursoredPageDto<AssignmentSummaryDto> {}
}
