/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.task;

import io.quarkiverse.bucket4j.runtime.RateLimited;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import java.net.URI;
import java.util.Set;
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.adapters.rest.task.dto.AddLabelToTaskRequest;
import org.codeberg.lorenzosm.core.adapters.rest.task.dto.CreateTaskRequest;
import org.codeberg.lorenzosm.core.adapters.rest.task.dto.GetTaskRequest;
import org.codeberg.lorenzosm.core.adapters.rest.task.dto.ListTasksRequest;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.task.in.AddLabelToTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.CreateTaskCommand;
import org.codeberg.lorenzosm.core.application.dto.task.in.GetTaskQuery;
import org.codeberg.lorenzosm.core.application.dto.task.in.TaskCursor;
import org.codeberg.lorenzosm.core.application.dto.task.out.TaskDto;
import org.codeberg.lorenzosm.core.application.dto.task.out.TaskSummaryDto;
import org.codeberg.lorenzosm.core.application.services.task.TaskService;
import org.codeberg.lorenzosm.core.domain.model.task.Task;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/tasks")
@Tag(name = "tasks")
// FIXME: [portability] use a framework-independent solution
@RateLimited(bucket = "group1")
public class TaskResource {

  private final TaskService taskService;
  private final TaskAuthorizationService authorizationService;
  private final TaskRequestMapper requestMapper;
  private final LoggedUser subject;

  @Inject
  TaskResource(
      @Nonnull TaskService taskService,
      @Nonnull TaskAuthorizationService authorizationService,
      @Nonnull TaskRequestMapper requestMapper,
      @Nonnull LoggedUser subject) {
    this.taskService = taskService;
    this.authorizationService = authorizationService;
    this.requestMapper = requestMapper;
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
              schema = @Schema(implementation = TaskDto.class)))
  public Response createTask(@Valid CreateTaskRequest request) {
    final UserId creator = authorizationService.authorizeCreate();

    final CreateTaskCommand createCommand = requestMapper.toCommand(request, creator);

    final TaskDto task = taskService.createTask(createCommand);

    final URI location =
        UriBuilder.fromResource(TaskResource.class)
            .path(TaskResource.class, "getTask")
            .resolveTemplate("id", task.getId())
            .build();

    return Response.created(location).entity(task).build();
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
  public CursoredPageDto<TaskSummaryDto> listTasks(@Valid @BeanParam ListTasksRequest request) {
    final Query<Task, TaskCursor> query = requestMapper.toQuery(request);

    // FIXME: [security] [bug] a professor is not able to view tasks from their spaces.
    final Query<Task, TaskCursor> authorizedQuery = authorizationService.authorizeList(query);

    return taskService.listTasks(authorizedQuery);
  }

  @GET
  @Path("/{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getTask", summary = "Retrieve a task by id.")
  public TaskDto getTask(@Valid @BeanParam GetTaskRequest request) {
    final GetTaskQuery query = requestMapper.toQuery(request, subject);

    final GetTaskQuery authorizedQuery = authorizationService.authorizeGet(query);

    return taskService.getTask(authorizedQuery);
  }

  @POST
  @Path("{id}/labels")
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "addLabelToTask", summary = "Add a label to a task.")
  public Set<LabelSummaryDto> addLabelToTask(
      @PathParam("id")
      @Parameter(description = "Identifier of the task.", required = true)
      @NotBlank(message = "{task.add_label.task_id.blank}")
      String taskId,

      @Valid AddLabelToTaskRequest request) {
    final AddLabelToTaskCommand command = requestMapper.toCommand(request, taskId);

    authorizationService.authorizeAssignTaskLabel(command);

    return taskService.addLabelToTask(command);
  }

  @Schema(
      name = "TasksPage",
      description =
          "A cursored page of tasks. More tasks may be fetched via cursor-based pagination.")
  abstract static class TasksCursoredPageDto extends CursoredPageDto<TaskSummaryDto> {}
}
