/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label;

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
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.command.LabelCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query.LabelListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.out.LabelCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.out.LabelResponse;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.command.LabelCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.command.LabelUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelsCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.LabelService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("labels")
@Tag(name = "labels")
// TODO: [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
public class LabelResource {

  private final LabelService labelService;
  private final LabelRequestMapper requestMapper;
  private final LabelAuthorizationService authzService;
  private final LabelCapabilitiesFactory capabilitiesFactory;
  private final UserIdentity subject;
  private final IdMapper idMapper;

  @Inject
  public LabelResource(
      @Nonnull LabelService labelService,
      @Nonnull LabelRequestMapper requestMapper,
      @Nonnull LabelAuthorizationService authzService,
      @Nonnull LabelCapabilitiesFactory capabilitiesFactory,
      @Nonnull UserIdentity subject,
      @Nonnull IdMapper idMapper) {
    this.labelService = labelService;
    this.requestMapper = requestMapper;
    this.authzService = authzService;
    this.capabilitiesFactory = capabilitiesFactory;
    this.subject = subject;
    this.idMapper = idMapper;
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createLabel", description = "Create a label in a space.")
  @APIResponse(
      responseCode = "201",
      description = "The created label.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = LabelResponse.class)))
  public Response createLabel(
      @NotNull @Valid LabelCreationRequest request,
      @Valid @BeanParam LabelFetchOptionsDto fetchOptionsDto) {
    final LabelCreationCommand creationCmd = requestMapper.toCreationCommand(request);
    final UserIdExt subjectId = authzService.authorizeLabelCreation(creationCmd);
    final LabelFetchOptions fetchOptions = requestMapper.toFetchOptions(fetchOptionsDto, subjectId);

    final LabelDto label = labelService.createLabel(creationCmd, fetchOptions);

    final LabelResponse labelResponse = toResponse(label, fetchOptions);
    final URI location =
        UriBuilder.fromResource(LabelResource.class)
            .path(LabelResource.class, "getLabel")
            .resolveTemplate("id", label.id())
            .build();
    return Response.created(location).entity(labelResponse).build();
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "listLabels", summary = "List labels matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of labels.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = LabelsCursoredPageDto.class)))
  public @NotNull CursoredPageDto<@Valid LabelDto> listLabels(
      @Valid @BeanParam LabelListRequest request) {
    final LabelListQuery query = requestMapper.toListQuery(request);
    final LabelListQuery authorizedQuery = authzService.authorizeLabelListQuery(query);
    return labelService.listLabels(authorizedQuery);
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getLabel", summary = "Fetch a label by id.")
  public @NotNull @Valid LabelResponse getLabel(@Valid @BeanParam LabelFetchRequest request) {
    final LabelFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final LabelFetchQuery authorizedQuery = authzService.authorizeLabelFetchQuery(query);
    final LabelDto label = labelService.getLabel(authorizedQuery);
    return toResponse(label, authorizedQuery.fetchOptions());
  }

  @PATCH
  @Path("{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateLabel", summary = "Update a label by id.")
  @RequestBody(
      content =
          @Content(schema = @Schema(description = "Patch to apply to the label.", required = true)))
  public @NotNull @Valid LabelResponse updateLabel(
      @Valid @BeanParam LabelFetchRequest request,
      @NotNull(message = "{common.patch.body.required}") JsonNode patch) {
    final LabelFetchQuery query = requestMapper.toFetchQuery(request.labelId());
    final LabelDto existingLabel = labelService.getLabel(query);
    final LabelUpdateCommand updateCmd = requestMapper.toUpdateCommand(existingLabel, patch);
    final UserIdExt subjectId = authzService.authorizeLabelUpdate(query.labelId());
    final LabelFetchOptions fetchOptions =
        requestMapper.toFetchOptions(request.fetchOptions(), subjectId);

    final LabelDto updatedLabel = labelService.updateLabel(updateCmd, fetchOptions);

    return toResponse(updatedLabel, fetchOptions);
  }

  @DELETE
  @Path("{id}")
  @Operation(operationId = "deleteLabel", summary = "Delete a label by id.")
  public void deleteLabel(@PathParam("id") String labelIdString) {
    final LabelIdExt labelId =
        idMapper.toDomainThrowingOnInvalid(
            labelIdString, LabelIdExt::of, LabelException::ofNotFound);
    authzService.authorizeLabelTombstoning(labelId);
    labelService.tombstoneLabel(labelId);
  }

  @GET
  @Path("{id}/capabilities")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "getLabelCapabilities",
      summary = "Get capabilities the authenticated user has on a label.")
  public @NotNull @Valid LabelCapabilitiesDto getCapabilities(
      @PathParam("id") String labelIdString) {
    final LabelIdExt labelId =
        idMapper.toDomainThrowingOnInvalid(
            labelIdString, LabelIdExt::of, LabelException::ofNotFound);
    final LabelCapabilities<DomainCapability> domainCapabilities =
        labelService.getLabelDomainCapabilities(labelId, subject.getId());
    return capabilitiesFactory.constructLabelCapabilities(labelId, domainCapabilities);
  }

  private @Nonnull LabelResponse toResponse(
      @Nonnull LabelDto label, @Nonnull LabelFetchOptions fetchOptions) {
    return new LabelResponse(
        label,
        fetchOptions.fieldsToInclude().contains(LabelFetchOptionalField.CAPABILITIES)
            ? capabilitiesFactory.constructLabelCapabilities(label)
            : null);
  }
}
