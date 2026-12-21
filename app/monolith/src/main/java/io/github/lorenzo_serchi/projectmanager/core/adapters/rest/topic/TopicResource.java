/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic;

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
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.LabelAssignmentRequest;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.command.TopicCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query.TopicFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query.TopicFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query.TopicListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.out.TopicResponse;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.command.TopicCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.command.TopicLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.command.TopicUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out.TopicDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out.TopicsCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.TopicService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("topics")
@Tag(name = "topics")
// TODO [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
public class TopicResource {

  private final TopicRequestMapper requestMapper;
  private final TopicAuthorizationService authzService;
  private final TopicCapabilitiesFactory capabilitiesFactory;
  private final TopicService topicService;
  private final UserIdentity subject;
  private final IdMapper idMapper;

  @Inject
  public TopicResource(
      @Nonnull TopicRequestMapper requestMapper,
      @Nonnull TopicAuthorizationService authzService,
      @Nonnull TopicCapabilitiesFactory capabilitiesFactory,
      @Nonnull TopicService topicService,
      @Nonnull UserIdentity subject,
      @Nonnull IdMapper idMapper) {
    this.requestMapper = requestMapper;
    this.authzService = authzService;
    this.capabilitiesFactory = capabilitiesFactory;
    this.topicService = topicService;
    this.subject = subject;
    this.idMapper = idMapper;
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createTopic", summary = "Create a topic in an assignment.")
  @APIResponse(
      responseCode = "201",
      description = "The created topic.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = TopicResponse.class)))
  public Response createTopic(
      @NotNull @Valid TopicCreationRequest request,
      @Valid @BeanParam TopicFetchOptionsDto fetchOptionsDto) {
    final UserIdExt creatorUserId = authzService.authorizeTopicCreation();
    final TopicCreationCommand creationCmd =
        requestMapper.toCreationCommand(request, creatorUserId);
    final TopicFetchOptions fetchOptions =
        requestMapper.toFetchOptions(fetchOptionsDto, creatorUserId);

    final TopicDto topic = topicService.createTopic(creationCmd, fetchOptions);

    final TopicResponse topicResponse = toResponse(topic, fetchOptions);
    final URI location =
        UriBuilder.fromResource(TopicResource.class)
            .path(TopicResource.class, "getTopic")
            .resolveTemplate("id", topic.id())
            .build();
    return Response.created(location).entity(topicResponse).build();
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "listTopics", summary = "List topics matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of topics.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = TopicsCursoredPageDto.class)))
  public @NotNull CursoredPageDto<@Valid TopicDto> listTopics(
      @Valid @BeanParam TopicListRequest request) {
    final TopicListQuery query = requestMapper.toListQuery(request);
    final TopicListQuery authorizedQuery = authzService.authorizeTopicListQuery(query);
    return topicService.listTopics(authorizedQuery);
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getTopic", summary = "Fetch a topic by id.")
  public @NotNull @Valid TopicResponse getTopic(@Valid @BeanParam TopicFetchRequest request) {
    final TopicFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final TopicFetchQuery authorizedQuery = authzService.authorizeTopicFetchQuery(query);
    final TopicDto topic = topicService.getTopic(authorizedQuery);
    return toResponse(topic, authorizedQuery.fetchOptions());
  }

  @PATCH
  @Path("{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateTopic", summary = "Update a topic by id.")
  @RequestBody(
      content =
          @Content(schema = @Schema(description = "Patch to apply to the topic.", required = true)))
  public @NotNull @Valid TopicResponse updateTopic(
      @Valid @BeanParam TopicFetchRequest request,
      @NotNull(message = "{common.patch.body.required}") JsonNode patch) {
    final TopicFetchQuery query = requestMapper.toFetchQuery(request.topicId());
    final TopicDto existingTopic = topicService.getTopic(query);
    final TopicUpdateCommand updateCmd = requestMapper.toUpdateCommand(existingTopic, patch);
    final UserIdExt subjectId = authzService.authorizeTopicUpdate(existingTopic);
    final TopicFetchOptions fetchOptions =
        requestMapper.toFetchOptions(request.fetchOptions(), subjectId);

    final TopicDto updatedTopic = topicService.updateTopic(updateCmd, fetchOptions);

    return toResponse(updatedTopic, fetchOptions);
  }

  @DELETE
  @Path("{id}")
  @Operation(operationId = "deleteTopic", summary = "Delete a topic by id.")
  public void deleteTopic(@PathParam("id") String topicIdString) {
    final TopicIdExt topicId =
        idMapper.toDomainThrowingOnInvalid(
            topicIdString, TopicIdExt::of, TopicException::ofNotFound);
    authzService.authorizeTopicTombstoning(topicId);
    topicService.tombstoneTopic(topicId);
  }

  @POST
  @Path("{id}/labels")
  @Consumes(MediaType.APPLICATION_JSON)
  @Operation(operationId = "addLabelToTopic", summary = "Add a label to a topic.")
  public void addLabelToTopic(
      @PathParam("id") @Parameter(description = "Identifier of the topic.", required = true)
          String topicId,
      @NotNull @Valid LabelAssignmentRequest request) {
    final TopicLabelAssignmentCommand command =
        requestMapper.toLabelAssignmentCommand(topicId, request.labelId());
    authzService.authorizeTopicLabelAssignment(command);
    topicService.addLabelToTopic(command);
  }

  @DELETE
  @Path("{topicId}/labels/{labelId}")
  @Operation(operationId = "removeLabelFromTopic", summary = "Remove a label from a topic.")
  public void removeLabelFromTopic(
      @PathParam("topicId") @Parameter(description = "Identifier of the topic.", required = true)
          String topicId,
      @PathParam("labelId")
          @Parameter(
              description = "Identifier of the label to remove from the topic.",
              required = true)
          String labelId) {
    final TopicLabelAssignmentCommand command =
        requestMapper.toLabelAssignmentCommand(topicId, labelId);
    authzService.authorizeTopicLabelRemoval(command);
    topicService.removeLabelFromTopic(command);
  }

  private @Nonnull TopicResponse toResponse(
      @Nonnull TopicDto topic, @Nonnull TopicFetchOptions fetchOptions) {
    return new TopicResponse(
        topic,
        fetchOptions.fieldsToInclude().contains(TopicFetchOptionalField.CAPABILITIES)
            ? capabilitiesFactory.constructTopicCapabilities(topic)
            : null);
  }
}
