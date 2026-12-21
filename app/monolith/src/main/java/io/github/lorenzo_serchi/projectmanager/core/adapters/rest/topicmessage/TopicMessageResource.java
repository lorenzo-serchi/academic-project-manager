/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage;

import static io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto.emptyPage;

import com.fasterxml.jackson.databind.JsonNode;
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
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.TopicResource;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.dto.in.command.TopicMessageCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.dto.in.query.TopicMessageFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.dto.in.query.TopicMessageFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.dto.in.query.TopicMessageListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.dto.out.TopicMessageResponse;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.command.TopicMessageCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.command.TopicMessageUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.out.TopicMessageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.out.TopicMessagesCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.TopicMessageService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("topic-messages")
@Tag(name = "topicMessages")
public class TopicMessageResource {

  private final TopicMessageService topicMessageService;
  private final TopicMessageRequestMapper requestMapper;
  private final TopicMessageAuthorizationService authzService;
  private final TopicMessageCapabilitiesFactory capabilitiesFactory;
  private final UserIdentity subject;
  private final IdMapper idMapper;

  @Inject
  public TopicMessageResource(
      @Nonnull TopicMessageService topicMessageService,
      @Nonnull TopicMessageRequestMapper requestMapper,
      @Nonnull TopicMessageAuthorizationService authzService,
      @Nonnull TopicMessageCapabilitiesFactory capabilitiesFactory,
      @Nonnull UserIdentity subject,
      @Nonnull IdMapper idMapper) {
    this.topicMessageService = topicMessageService;
    this.requestMapper = requestMapper;
    this.authzService = authzService;
    this.capabilitiesFactory = capabilitiesFactory;
    this.subject = subject;
    this.idMapper = idMapper;
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createMessage", summary = "Create a message in a topic.")
  @APIResponse(
      responseCode = "201",
      description = "The created topic message.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = TopicMessageResponse.class)))
  public Response createMessage(
      @NotNull @Valid TopicMessageCreationRequest request,
      @Valid @BeanParam TopicMessageFetchOptionsDto fetchOptionsDto) {
    final UserIdExt creatorUserId = authzService.authorizeMessageCreation();
    final TopicMessageCreationCommand creationCmd =
        requestMapper.toCreationCommand(request, creatorUserId);
    final TopicMessageFetchOptions fetchOptions =
        requestMapper.toFetchOptions(fetchOptionsDto, creatorUserId);

    final TopicMessageDto message = topicMessageService.createMessage(creationCmd, fetchOptions);

    final TopicMessageResponse topicMessageResponse = toResponse(message, fetchOptions);
    final URI location =
        UriBuilder.fromResource(TopicResource.class)
            .path(TopicMessageResource.class, "getMessage")
            .resolveTemplate("id", message.id())
            .build();
    return Response.created(location).entity(topicMessageResponse).build();
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "listMessages",
      summary = "List messages of a topic matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of messages.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = TopicMessagesCursoredPageDto.class)))
  public @NotNull CursoredPageDto<@Valid TopicMessageDto> listMessages(
      @Valid @BeanParam TopicMessageListRequest request) {
    return requestMapper
        .toListQuery(request)
        .map(
            query -> {
              final TopicMessageListQuery authorizedQuery =
                  authzService.authorizeMessageListQuery(query);
              return topicMessageService.listMessages(authorizedQuery);
            })
        .orElse(emptyPage());
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getMessage", summary = "Fetch a message by id.")
  public @NotNull @Valid TopicMessageResponse getMessage(
      @Valid @BeanParam TopicMessageFetchRequest request) {
    final TopicMessageFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final TopicMessageFetchQuery authorizedQuery = authzService.authorizeMessageFetchQuery(query);
    final TopicMessageDto message = topicMessageService.getMessage(authorizedQuery);
    return toResponse(message, authorizedQuery.fetchOptions());
  }

  @PATCH
  @Path("{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateMessage", summary = "Update a topic message by id.")
  @RequestBody(
      content =
          @Content(
              schema = @Schema(description = "Patch to apply to the message.", required = true)))
  public @NotNull @Valid TopicMessageResponse updateMessage(
      @Valid @BeanParam TopicMessageFetchRequest request,
      @NotNull(message = "{common.patch.body.required}") JsonNode patch) {
    final TopicMessageFetchQuery query = requestMapper.toFetchQuery(request.messageId());
    final TopicMessageDto existingMessage = topicMessageService.getMessage(query);
    final UserIdExt subjectId = authzService.authorizeMessageUpdate(existingMessage);
    final TopicMessageUpdateCommand updateCmd =
        requestMapper.toUpdateCommand(existingMessage, patch);
    final TopicMessageFetchOptions fetchOptions =
        requestMapper.toFetchOptions(request.fetchOptions(), subjectId);

    final TopicMessageDto updatedMessage =
        topicMessageService.updateMessage(updateCmd, fetchOptions);

    return toResponse(updatedMessage, fetchOptions);
  }

  @DELETE
  @Path("{id}")
  @Operation(operationId = "deleteMessage", summary = "Delete a topic message by id.")
  public void deleteMessage(@PathParam("id") @Nonnull String messageIdString) {
    final TopicMessageIdExt messageId =
        idMapper.toDomainThrowingOnInvalid(
            messageIdString, TopicMessageIdExt::of, TopicMessageException::ofNotFound);
    authzService.authorizeMessageTombstoning(messageId);
    topicMessageService.tombstoneMessage(messageId);
  }

  private @Nonnull TopicMessageResponse toResponse(
      @Nonnull TopicMessageDto message, @Nonnull TopicMessageFetchOptions fetchOptions) {
    return new TopicMessageResponse(
        message,
        fetchOptions.fieldsToInclude().contains(TopicMessageFetchOptionalField.CAPABILITIES)
            ? capabilitiesFactory.constructTopicMessageCapabilities(message)
            : null);
  }
}
