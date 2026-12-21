/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request;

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
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.creation.RequestCreationReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.command.review.RequestReviewReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.query.RequestFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.query.RequestFetchReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.in.query.RequestListReq;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.dto.out.RequestResponse;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.request.requestmappers.RequestReqMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation.RequestCreationCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.review.RequestReviewCmd;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.query.RequestListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestsCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.RequestService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("requests")
@Tag(name = "requests")
// TODO [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
public class RequestResource {

  private final RequestAuthorizationService authzService;
  private final RequestReqMapper reqMapper;
  private final RequestService requestService;
  private final RequestCapabilitiesFactory capabilitiesFactory;
  private final UserIdentity subject;

  @Inject
  public RequestResource(
      @Nonnull RequestAuthorizationService authzService,
      @Nonnull RequestReqMapper reqMapper,
      @Nonnull RequestService requestService,
      @Nonnull RequestCapabilitiesFactory capabilitiesFactory,
      @Nonnull UserIdentity subject) {
    this.authzService = authzService;
    this.reqMapper = reqMapper;
    this.requestService = requestService;
    this.capabilitiesFactory = capabilitiesFactory;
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
              schema = @Schema(implementation = RequestResponse.class)))
  public Response createRequest(
      @NotNull @Valid RequestCreationReq creationReq,
      @Valid @BeanParam RequestFetchOptionsDto fetchOptionsDto) {
    final UserIdExt creatorUserId = authzService.authorizeRequestCreation(creationReq);
    final RequestCreationCmd creationCmd = reqMapper.toCreationCommand(creationReq, creatorUserId);
    final RequestFetchOptions fetchOptions =
        reqMapper.toFetchOptions(fetchOptionsDto, creatorUserId);

    final RequestDto requestDto = requestService.createRequest(creationCmd, fetchOptions);
    // FIXME [readability] unfortunate alignment ('request') of Domain concept with Architecture
    final RequestResponse requestResponseDto = toResponse(requestDto, fetchOptions);

    final URI location =
        UriBuilder.fromResource(RequestResource.class)
            .path(RequestResource.class, "getRequest")
            .resolveTemplate("id", requestDto.id())
            .build();
    return Response.created(location).entity(requestResponseDto).build();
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
  public @NotNull CursoredPageDto<@NotNull RequestDto> listRequests(
      @Valid @BeanParam RequestListReq request) {
    final RequestListQuery query = reqMapper.toListQuery(request, subject.getId());
    if (query == null) {
      return CursoredPageDto.emptyPage();
    }
    final RequestListQuery authorizedQuery = authzService.authorizeRequestListQuery(query);
    return requestService.listRequests(authorizedQuery);
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getRequest", summary = "Fetch a request by id.")
  public @NotNull @Valid RequestResponse getRequest(@Valid @BeanParam RequestFetchReq req) {
    final RequestFetchQuery query = reqMapper.toFetchQuery(req, subject.getId());
    final RequestFetchQuery authorizedQuery = authzService.authorizeRequestFetchQuery(query);
    final RequestDto requestDto = requestService.getRequest(authorizedQuery);
    return toResponse(requestDto, authorizedQuery.fetchOptions());
  }

  @POST
  @Path("{id}/decision")
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "reviewRequest", summary = "Review a request by id.")
  @APIResponse(
      responseCode = "201",
      description = "The decision made by reviewing the request.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = RequestResponse.class)))
  public @NotNull @Valid RequestResponse reviewRequest(
      @Valid @BeanParam RequestFetchReq request,
      @NotNull @Valid RequestReviewReq requestReviewReq) {
    final UserIdExt subjectId = authzService.authorizeRequestReview();
    final RequestReviewCmd command =
        reqMapper.toReviewCommand(requestReviewReq, request.requestId(), subjectId);
    final RequestFetchOptions fetchOptions =
        reqMapper.toFetchOptions(request.fetchOptions(), subjectId);

    final RequestDto requestDto = requestService.reviewRequest(command, fetchOptions);

    return toResponse(requestDto, fetchOptions);
  }

  // TODO [api] [feature] DELETE requests/{id}

  private @Nonnull RequestResponse toResponse(
      @Nonnull RequestDto requestDto, @Nonnull RequestFetchOptions fetchOptions) {
    return new RequestResponse(
        requestDto,
        fetchOptions.fieldsToInclude().contains(RequestFetchOptionalField.CAPABILITIES)
            ? capabilitiesFactory.constructRequestCapabilities(requestDto)
            : null);
  }
}
