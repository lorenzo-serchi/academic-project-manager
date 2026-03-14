/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.request;

import io.quarkiverse.bucket4j.runtime.RateLimited;
import jakarta.annotation.Nonnull;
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
import org.codeberg.lorenzosm.common.adapters.rest.auth.LoggedUser;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.GetRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.ListRequestsReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.creation.CreateRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.dto.review.ReviewRequestReq;
import org.codeberg.lorenzosm.core.adapters.rest.request.requestmappers.RequestReqMapper;
import org.codeberg.lorenzosm.core.application.dto.request.in.GetRequestQuery;
import org.codeberg.lorenzosm.core.application.dto.request.in.RequestCursor;
import org.codeberg.lorenzosm.core.application.dto.request.in.creation.CreateRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.in.review.ReviewRequestCmd;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.core.application.services.request.RequestService;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/requests")
@Tag(name = "requests")
// FIXME: [portability] use a framework-independent solution
@RateLimited(bucket = "group1")
public class RequestResource {

  private final RequestAuthorizationService authorizationService;
  private final RequestReqMapper reqMapper;
  private final RequestService requestService;
  private final LoggedUser subject;

  RequestResource(
      @Nonnull RequestAuthorizationService authorizationService,
      @Nonnull RequestReqMapper reqMapper,
      @Nonnull RequestService requestService,
      @Nonnull LoggedUser subject) {
    this.authorizationService = authorizationService;
    this.reqMapper = reqMapper;
    this.requestService = requestService;
    this.subject = subject;
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createRequest", summary = "Create a request in a space.")
  @APIResponse(
      responseCode = "201",
      description = "The created request.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = RequestDto.class)))
  public Response createRequest(@Valid CreateRequestReq createRequest) {
    final UserId creator = authorizationService.authorizeCreate();

    final CreateRequestCmd createCommand = reqMapper.toCommand(createRequest, creator);

    final RequestDto request = requestService.createRequest(createCommand);

    final URI location =
        UriBuilder.fromResource(RequestResource.class)
            .path(RequestResource.class, "getRequest")
            .resolveTemplate("id", request.getId())
            .build();

    return Response.created(location).entity(request).build();
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "listRequests", summary = "List requests matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of requests.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = RequestsCursoredPageDto.class)))
  public CursoredPageDto<RequestDto> listRequests(@Valid @BeanParam ListRequestsReq request) {
    final Query<Request, RequestCursor> query = reqMapper.toQuery(request, subject.getId());

    if (query == null) {
      return CursoredPageDto.emptyPage();
    }

    final Query<Request, RequestCursor> authorizedQuery = authorizationService.authorizeList(query);

    return requestService.listRequests(authorizedQuery);
  }

  @GET
  @Path("/{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getRequest", summary = "Retrieve a request by id.")
  public RequestDto getRequest(@Valid @BeanParam GetRequestReq request) {
    final GetRequestQuery query = reqMapper.toQuery(request);

    final GetRequestQuery authorizedQuery = authorizationService.authorizeGet(query);

    return requestService.getRequest(authorizedQuery);
  }

  @POST
  @Path("/{id}/decision")
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "reviewRequest", summary = "Review a request by id.")
  @APIResponse(
      responseCode = "201",
      description = "The decision made by reviewing the request.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = RequestDto.class)))
  public Response reviewRequest(
      @PathParam("id")
      @Parameter(description = "Identifier of the request to review.", required = true)
      @NotBlank(message = "{request_review.create.request_id.blank}")
      @Nonnull String requestId,

      @Valid ReviewRequestReq reviewRequestReq) {
    final UserId subjectId = authorizationService.authorizeRequestReview();

    final ReviewRequestCmd command = reqMapper.toCommand(reviewRequestReq, requestId, subjectId);

    final RequestDto request = requestService.reviewRequest(command);

    final URI location =
        UriBuilder.fromResource(RequestResource.class)
            .path(RequestResource.class, "getRequest")
            .resolveTemplate("id", requestId)
            .build();

    return Response.created(location).entity(request).build();
  }

  @Schema(
      name = "RequestsPage",
      description =
          "A cursored page of requests. More requests may be fetched via cursor-based pagination.")
  abstract static class RequestsCursoredPageDto extends CursoredPageDto<RequestDto> {}
}
