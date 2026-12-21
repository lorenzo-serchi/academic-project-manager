/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task;

import com.fasterxml.jackson.databind.JsonNode;
import io.quarkiverse.bucket4j.runtime.RateLimited;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.LabelAssignmentRequest;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.command.TaskCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query.TaskFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query.TaskFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.in.query.TaskListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.out.TaskResponse;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.command.TaskUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.in.query.TaskListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TaskDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.task.out.TasksCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.TaskService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.TaskIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("tasks")
@Tag(name = "tasks")
// TODO [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
public class TaskResource {

  private final TaskService taskService;
  private final TaskAuthorizationService authzService;
  private final TaskCapabilitiesFactory capabilitiesFactory;
  private final TaskRequestMapper requestMapper;
  private final IdMapper idMapper;
  private final UserIdentity subject;

  @Inject
  public TaskResource(
      @Nonnull TaskService taskService,
      @Nonnull TaskAuthorizationService authzService,
      @Nonnull TaskCapabilitiesFactory capabilitiesFactory,
      @Nonnull TaskRequestMapper requestMapper,
      @Nonnull IdMapper idMapper,
      @Nonnull UserIdentity subject) {
    this.taskService = taskService;
    this.authzService = authzService;
    this.capabilitiesFactory = capabilitiesFactory;
    this.requestMapper = requestMapper;
    this.idMapper = idMapper;
    this.subject = subject;
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createTask", summary = "Create a task in a space.")
  @APIResponse(
      responseCode = "201",
      description = "The created task.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = TaskResponse.class)))
  public Response createTask(
      @NotNull @Valid TaskCreationRequest request,
      @Valid @BeanParam TaskFetchOptionsDto fetchOptionsDto) {
    final UserIdExt creatorUserId = authzService.authorizeTaskCreation();
    final TaskCreationCommand creationCmd = requestMapper.toCreationCommand(request, creatorUserId);
    final TaskFetchOptions fetchOptions =
        requestMapper.toFetchOptions(fetchOptionsDto, creatorUserId);

    final TaskDto task = taskService.createTask(creationCmd, fetchOptions);

    final TaskResponse taskResponse = toResponse(task, fetchOptions);
    final URI location =
        UriBuilder.fromResource(TaskResource.class)
            .path(TaskResource.class, "getTask")
            .resolveTemplate("id", task.id())
            .build();
    return Response.created(location).entity(taskResponse).build();
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "listTasks", summary = "List tasks matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of tasks.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = TasksCursoredPageDto.class)))
  public @NotNull CursoredPageDto<@Valid TaskDto> listTasks(
      @Valid @BeanParam TaskListRequest request) {
    final TaskListQuery query = requestMapper.toListQuery(request);
    final TaskListQuery authorizedQuery = authzService.authorizeTaskListQuery(query);
    return taskService.listTasks(authorizedQuery);
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getTask", summary = "Fetch a task by id.")
  public @NotNull @Valid TaskResponse getTask(@Valid @BeanParam TaskFetchRequest request) {
    final TaskFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final TaskFetchQuery authorizedQuery = authzService.authorizeTaskFetchFetchQuery(query);
    final TaskDto task = taskService.getTask(authorizedQuery);
    return toResponse(task, authorizedQuery.fetchOptions());
  }

  @PATCH
  @Path("{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateTask", summary = "Update a task by id.")
  @RequestBody(
      content =
          @Content(schema = @Schema(description = "Patch to apply to the task.", required = true)))
  public @NotNull @Valid TaskResponse updateTask(
      @Valid @BeanParam TaskFetchRequest request,
      @NotNull(message = "{common.patch.body.required}") JsonNode patch) {
    final TaskFetchQuery query = requestMapper.toFetchQuery(request.taskId());
    final TaskDto existingTask = taskService.getTask(query);
    final TaskUpdateCommand updateCmd = requestMapper.toUpdateCommand(existingTask, patch);
    final UserIdExt subjectId = authzService.authorizeTaskUpdate(existingTask);
    final TaskFetchOptions fetchOptions =
        requestMapper.toFetchOptions(request.fetchOptions(), subjectId);

    final TaskDto updatedTask = taskService.updateTask(updateCmd, fetchOptions);

    return toResponse(updatedTask, fetchOptions);
  }

  @DELETE
  @Path("{id}")
  @Operation(operationId = "deleteTask", summary = "Delete a task by id.")
  public void deleteTask(@PathParam("id") String taskIdString) {
    final TaskIdExt taskId =
        idMapper.toDomainThrowingOnInvalid(taskIdString, TaskIdExt::of, TaskException::ofNotFound);
    authzService.authorizeTaskTombstoning(taskId);
    taskService.tombstoneTask(taskId);
  }

  @POST
  @Path("{id}/labels")
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "addLabelToTask", summary = "Add a label to a task.")
  public void addLabelToTask(
      @PathParam("id")
          @Parameter(description = "Identifier of the task.", required = true)
          @NotBlank(message = "{task.add_label.task_id.blank}")
          String taskId,
      @NotNull @Valid LabelAssignmentRequest request) {
    final TaskLabelAssignmentCommand command =
        requestMapper.toLabelAssignmentCommand(taskId, request.labelId());
    authzService.authorizeTaskLabelAssignment(command);
    taskService.addLabelToTask(command);
  }

  @DELETE
  @Path("{taskId}/labels/{labelId}")
  @Operation(operationId = "removeLabelFromTask", summary = "Remove a label from a task.")
  public void removeLabelFromTask(
      @PathParam("taskId") @Parameter(description = "Identifier of the task.", required = true)
          String taskId,
      @PathParam("labelId")
          @Parameter(
              description = "Identifier of the label to remove from the task.",
              required = true)
          String labelId) {
    final TaskLabelAssignmentCommand command =
        requestMapper.toLabelAssignmentCommand(taskId, labelId);
    authzService.authorizeTaskLabelRemoval(command);
    taskService.removeLabelFromTask(command);
  }

  private @Nonnull TaskResponse toResponse(
      @Nonnull TaskDto task, @Nonnull TaskFetchOptions fetchOptions) {
    return new TaskResponse(
        task,
        fetchOptions.fieldsToInclude().contains(TaskFetchOptionalField.CAPABILITIES)
            ? capabilitiesFactory.constructTaskCapabilities(task)
            : null);
  }
}
