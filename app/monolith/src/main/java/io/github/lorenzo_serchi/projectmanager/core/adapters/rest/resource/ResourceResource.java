/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource;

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
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.command.ResourceCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query.FileDownloadRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query.ResourceFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query.ResourceFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.in.query.ResourceListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.out.ResourceCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resource.dto.out.ResourceResponse;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.command.ResourceUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.FileDownloadQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.in.query.ResourceListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.FileDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.ResourceCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.ResourceDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resource.out.ResourcesCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.ResourceService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("resources")
@Tag(name = "resources")
// FIXME [readability] ResourceController might be a less confusing name
public class ResourceResource {

  private final ResourceService resourceService;
  private final ResourceRequestMapper requestMapper;
  private final ResourceAuthorizationService authzService;
  private final ResourceCapabilitiesFactory capabilitiesFactory;
  private final UserIdentity subject;
  private final IdMapper idMapper;

  @Inject
  public ResourceResource(
      @Nonnull ResourceService resourceService,
      @Nonnull ResourceRequestMapper requestMapper,
      @Nonnull ResourceAuthorizationService authzService,
      @Nonnull ResourceCapabilitiesFactory capabilitiesFactory,
      @Nonnull UserIdentity subject,
      @Nonnull IdMapper idMapper) {
    this.resourceService = resourceService;
    this.requestMapper = requestMapper;
    this.authzService = authzService;
    this.capabilitiesFactory = capabilitiesFactory;
    this.subject = subject;
    this.idMapper = idMapper;
  }

  @POST
  @Consumes(MediaType.MULTIPART_FORM_DATA)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createResource", summary = "Create a resource in an assignment.")
  @APIResponse(
      responseCode = "201",
      description = "The created resources.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ResourceResponse.class)))
  // TODO [portability] [production] use a framework-independent solution
  @RateLimited(bucket = "user_intensive")
  @RateLimited(bucket = "total_intensive")
  public Response createResource(
      @NotNull @Valid ResourceCreationRequest request,
      @Valid @BeanParam ResourceFetchOptionsDto fetchOptionsDto) {
    final UserIdExt creatorUserId = authzService.authorizeResourceCreation();
    final ResourceCreationCommand creationCmd =
        requestMapper.toCreationCommand(request, creatorUserId);
    final ResourceFetchOptions fetchOptions =
        requestMapper.toFetchOptions(fetchOptionsDto, creatorUserId);

    final ResourceDto resource = resourceService.createResource(creationCmd, fetchOptions);

    final ResourceResponse resourceResponse = toResponse(resource, fetchOptions);
    final URI location =
        UriBuilder.fromResource(ResourceResource.class)
            .path(ResourceResource.class, "getResource")
            .resolveTemplate("id", resource.id())
            .build();
    return Response.created(location).entity(resourceResponse).build();
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "listResources",
      description = "List resources matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of resources.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ResourcesCursoredPageDto.class)))
  // TODO [portability] [production] use a framework-independent solution
  @RateLimited(bucket = "user_light")
  @RateLimited(bucket = "total_light")
  public @NotNull CursoredPageDto<@Valid ResourceDto> listResources(
      @Valid @BeanParam ResourceListRequest request) {
    final ResourceListQuery query = requestMapper.toListQuery(request);
    final ResourceListQuery authorizedQuery = authzService.authorizeResourceListQuery(query);
    return resourceService.listResources(authorizedQuery);
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  // TODO [portability] [production] use a framework-independent solution
  @RateLimited(bucket = "user_light")
  @RateLimited(bucket = "total_light")
  @Operation(operationId = "getResource", summary = "Fetch a resource by id.")
  public @NotNull @Valid ResourceResponse getResource(
      @Valid @BeanParam ResourceFetchRequest request) {
    final ResourceFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final ResourceFetchQuery authorizedQuery = authzService.authorizeResourceFetchQuery(query);
    final ResourceDto resource = resourceService.getResource(authorizedQuery);
    return toResponse(resource, authorizedQuery.fetchOptions());
  }

  @PATCH
  @Path("{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateResource", summary = "Update a resource by id.")
  @RequestBody(
      content =
          @Content(
              schema = @Schema(description = "Patch to apply to the resource.", required = true)))
  public @NotNull @Valid ResourceResponse updateResource(
      @Valid @BeanParam ResourceFetchRequest request,
      @NotNull(message = "{common.patch.body.required}") JsonNode patch) {
    final ResourceFetchQuery query = requestMapper.toFetchQuery(request.resourceId());
    final ResourceDto existingResource = resourceService.getResource(query);
    final UserIdExt actorUserId = authzService.authorizeResourceUpdate(existingResource);
    final ResourceUpdateCommand updateCmd =
        requestMapper.toUpdateCommand(existingResource, patch, actorUserId);
    final ResourceFetchOptions fetchOptions =
        requestMapper.toFetchOptions(request.fetchOptions(), actorUserId);

    final ResourceDto updatedResource = resourceService.updateResource(updateCmd, fetchOptions);

    return toResponse(updatedResource, fetchOptions);
  }

  @DELETE
  @Path("{id}")
  @Operation(operationId = "deleteResource", summary = "Delete a resource by id.")
  public void deleteResource(@PathParam("id") String resourceIdString) {
    final ResourceIdExt resourceId =
        idMapper.toDomainThrowingOnInvalid(
            resourceIdString, ResourceIdExt::of, ResourceException::ofNotFound);
    final UserIdExt actorUserId = authzService.authorizeResourceTombstoning(resourceId);
    resourceService.tombstoneResource(resourceId, actorUserId);
  }

  @GET
  @Path("{id}/data")
  // TODO [portability] [production] use a framework-independent solution
  @RateLimited(bucket = "user_intensive")
  @RateLimited(bucket = "total_intensive")
  @Operation(operationId = "downloadFile", summary = "Download a file by id.")
  public Response downloadFile(@Valid @BeanParam FileDownloadRequest request) {
    final FileDownloadQuery query = requestMapper.toDownloadQuery(request);
    final FileDownloadQuery authorizedQuery = authzService.authorizeFileDownload(query);
    final FileDto file = resourceService.downloadFile(authorizedQuery);
    return Response.ok(file.data(), file.mediaType())
        .header("Content-Disposition", "inline; filename=\"" + file.name() + "\"")
        .header("Content-Length", file.size())
        .build();
  }

  @GET
  @Path("{id}/capabilities")
  @Produces(MediaType.APPLICATION_JSON)
  // TODO [portability] [production] use a framework-independent solution
  @RateLimited(bucket = "user_light")
  @RateLimited(bucket = "total_light")
  @Operation(
      operationId = "getResourceCapabilities",
      summary = "Get capabilities the authenticated user has on a resource.")
  public @NotNull @Valid ResourceCapabilitiesDto getCapabilities(
      @PathParam("id") String resourceIdString) {
    final ResourceIdExt resourceId =
        idMapper.toDomainThrowingOnInvalid(
            resourceIdString, ResourceIdExt::of, ResourceException::ofNotFound);
    final ResourceCapabilities<DomainCapability> domainCapabilities =
        resourceService.getCapabilities(resourceId, subject.getId());
    return capabilitiesFactory.constructResourceCapabilities(resourceId, domainCapabilities);
  }

  @POST
  @Path("{id}/labels")
  @Consumes(MediaType.APPLICATION_JSON)
  @Operation(operationId = "addLabelToResource", summary = "Add a label to a resource.")
  public void addLabelToResource(
      @PathParam("id")
          @Parameter(description = "Identifier of the resource.", required = true)
          @NotBlank(message = "{resource.add_label.resource_id.blank}")
          String resourceId,
      @NotNull @Valid LabelAssignmentRequest request) {
    final ResourceLabelAssignmentCommand command =
        requestMapper.toLabelAssignmentCommand(resourceId, request.labelId());
    authzService.authorizeResourceLabelAssignment(command);
    resourceService.addLabelToResource(command);
  }

  @DELETE
  @Path("{resourceId}/labels/{labelId}")
  @Operation(operationId = "removeLabelFromResource", summary = "Remove a label from a resource.")
  public void removeLabelFromResource(
      @PathParam("resourceId")
          @Parameter(description = "Identifier of the resource.", required = true)
          String resourceId,
      @PathParam("labelId")
          @Parameter(
              description = "Identifier of the label to remove from the resource.",
              required = true)
          String labelId) {
    final ResourceLabelAssignmentCommand command =
        requestMapper.toLabelAssignmentCommand(resourceId, labelId);
    authzService.authorizeResourceLabelRemoval(command);
    resourceService.removeLabelFromResource(command);
  }

  private @Nonnull ResourceResponse toResponse(
      @Nonnull ResourceDto resource, @Nonnull ResourceFetchOptions fetchOptions) {
    return new ResourceResponse(
        resource,
        fetchOptions.fieldsToInclude().contains(ResourceFetchOptionalField.CAPABILITIES)
            ? capabilitiesFactory.constructResourceCapabilities(resource)
            : null);
  }
}
