/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.resource;

import io.quarkiverse.bucket4j.runtime.RateLimited;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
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
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.adapters.rest.resource.dto.CreateResourceRequest;
import org.codeberg.lorenzosm.core.adapters.rest.resource.dto.DownloadFileRequest;
import org.codeberg.lorenzosm.core.adapters.rest.resource.dto.GetResourceRequest;
import org.codeberg.lorenzosm.core.adapters.rest.resource.dto.ListResourcesRequest;
import org.codeberg.lorenzosm.core.application.dto.resource.in.CreateResourceCommand;
import org.codeberg.lorenzosm.core.application.dto.resource.in.DownloadFileQuery;
import org.codeberg.lorenzosm.core.application.dto.resource.in.GetResourceQuery;
import org.codeberg.lorenzosm.core.application.dto.resource.in.ResourceCursor;
import org.codeberg.lorenzosm.core.application.dto.resource.out.FileDto;
import org.codeberg.lorenzosm.core.application.dto.resource.out.ResourceDto;
import org.codeberg.lorenzosm.core.application.dto.resource.out.ResourceSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.resource.out.ResourcesCursoredPageDto;
import org.codeberg.lorenzosm.core.application.services.resource.ResourceService;
import org.codeberg.lorenzosm.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/resources")
@Tag(name = "resources")
public class ResourceResource {

  private final ResourceService resourceService;
  private final ResourceRequestMapper requestMapper;
  private final ResourceAuthorizationService authorizationService;

  @Inject
  ResourceResource(
      @Nonnull ResourceService resourceService,
      @Nonnull ResourceRequestMapper requestMapper,
      @Nonnull ResourceAuthorizationService authorizationService) {
    this.resourceService = resourceService;
    this.requestMapper = requestMapper;
    this.authorizationService = authorizationService;
  }

  @POST
  @Consumes(MediaType.MULTIPART_FORM_DATA)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createResource", summary = "Create a resource in an assignment.")
  @APIResponse(
      responseCode = "201",
      description = "The created resource.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = ResourceDto.class)))
  // FIXME: [portability] use a framework-independent solution
  @RateLimited(bucket = "group2")
  public Response createResource(@Valid CreateResourceRequest request) {
    final UserId subjectId = authorizationService.authorizeCreate();

    final CreateResourceCommand createCommand = requestMapper.toCommand(request, subjectId);

    final ResourceDto resource = resourceService.createResource(createCommand);

    final URI location =
        UriBuilder.fromResource(ResourceResource.class)
            .path(ResourceResource.class, "getResource")
            .resolveTemplate("id", resource.getId())
            .build();

    return Response.created(location).entity(resource).build();
  }

  @GET
  @Path("/{id}")
  @Produces
  // FIXME: [portability] use a framework-independent solution
  @RateLimited(bucket = "group1")
  @Operation(operationId = "getResource", summary = "Retrieve a resource by id.")
  public ResourceDto getResource(@Valid @BeanParam GetResourceRequest request) {
    final GetResourceQuery query = requestMapper.toQuery(request);

    final GetResourceQuery authorizedQuery = authorizationService.authorizeGet(query);

    return resourceService.getResource(authorizedQuery);
  }

  @GET
  @Path("/{id}/data")
  // FIXME: [portability] use a framework-independent solution
  @RateLimited(bucket = "group2")
  @Operation(operationId = "downloadFile", summary = "Download a file by id.")
  public Response downloadFile(@Valid @BeanParam DownloadFileRequest request) {
    final DownloadFileQuery query = requestMapper.toQuery(request);

    final DownloadFileQuery authorizedQuery = authorizationService.authorizeDownload(query);

    final FileDto file = resourceService.downloadFile(authorizedQuery);

    return Response.ok(file.data(), file.mediaType())
        .header("Content-Disposition", "attachment; filename=\"" + file.name() + "\"")
        .header("Content-Length", file.size())
        .build();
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
  // FIXME: [portability] use a framework-independent solution
  @RateLimited(bucket = "group1")
  public CursoredPageDto<ResourceSummaryDto> listResources(
      @Valid @BeanParam ListResourcesRequest request) {
    final Query<Resource, ResourceCursor> query = requestMapper.toQuery(request);

    final Query<Resource, ResourceCursor> authorizedQuery =
        authorizationService.authorizeList(query);

    return resourceService.listResources(authorizedQuery);
  }
}
