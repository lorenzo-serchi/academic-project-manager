/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space;

import static io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto.emptyPage;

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
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import java.net.URI;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.command.SpaceCreationRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceCapabilityCategoryDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceFetchOptionalFieldDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceFetchOptionsDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceStatisticsFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.out.SpaceResponse;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.out.SpacesResponse;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.out.capabilities.SpaceCapabilitiesDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.command.SpaceCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.command.SpaceUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceCapabilitiesFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceCapabilityCategory;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.stats.SpaceStatisticsDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacestatistic.in.SpaceStatisticsFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.services.SpaceService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path(SpaceResource.SPACES_PATH)
@Tag(name = "spaces")
// TODO [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
public class SpaceResource {

  public static final String SPACES_PATH = "spaces";

  private final SpaceService spaceService;
  private final SpaceAuthorizationService authzService;
  private final SpaceCapabilitiesFactory capabilitiesFactory;
  private final SpaceRequestMapper requestMapper;
  private final UserIdentity subject;
  private final IdMapper idMapper;

  @Inject
  public SpaceResource(
      @Nonnull SpaceService spaceService,
      @Nonnull SpaceAuthorizationService authzService,
      @Nonnull SpaceCapabilitiesFactory capabilitiesFactory,
      @Nonnull SpaceRequestMapper requestMapper,
      @Nonnull UserIdentity subject,
      @Nonnull IdMapper idMapper) {
    this.spaceService = spaceService;
    this.authzService = authzService;
    this.capabilitiesFactory = capabilitiesFactory;
    this.requestMapper = requestMapper;
    this.subject = subject;
    this.idMapper = idMapper;
  }

  @POST
  @Consumes(MediaType.APPLICATION_JSON)
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "createSpace", summary = "Create a space.")
  @APIResponse(
      responseCode = "201",
      description = "The created space.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = SpaceResponse.class)))
  public Response createSpace(
      @NotNull @Valid SpaceCreationRequest creationRequest,
      @Valid @BeanParam SpaceFetchOptionsDto fetchOptionsDto) {
    final UserIdExt creatorUserId = authzService.authorizeSpaceCreation();
    final SpaceCreationCommand creationCmd =
        requestMapper.toCreationCommand(creationRequest, creatorUserId);
    final SpaceFetchOptions fetchOptions =
        requestMapper.toFetchOptions(fetchOptionsDto, creatorUserId);

    final SpaceDto space = spaceService.createSpace(creationCmd, fetchOptions);

    final SpaceResponse spaceResponse = toResponse(space, fetchOptions);
    final URI location =
        UriBuilder.fromResource(SpaceResource.class)
            .path(SpaceResource.class, "getSpace")
            .resolveTemplate("id", space.id())
            .build();
    return Response.created(location).entity(spaceResponse).build();
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "listSpaces", summary = "List spaces matching specified filters.")
  public @NotNull @Valid SpacesResponse listSpaces(@Valid @BeanParam SpaceListRequest request) {
    return toResponse(
        requestMapper
            .toListQuery(request, subject.getId())
            .map(
                query -> {
                  final SpaceListQuery authorizedQuery =
                      authzService.authorizeSpaceListQuery(query);
                  return spaceService.listSpaces(authorizedQuery);
                })
            .orElse(emptyPage()));
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getSpace", summary = "Fetch a space by id.")
  public @NotNull @Valid SpaceResponse getSpace(@Valid @BeanParam SpaceFetchRequest request) {
    final SpaceFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final SpaceFetchQuery authorizedQuery = authzService.authorizeSpaceFetchQuery(query);
    final SpaceDto space = spaceService.getSpace(authorizedQuery);
    return toResponse(space, authorizedQuery.fetchOptions());
  }

  @PATCH
  @Path("{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateSpace", summary = "Update a space by id.")
  @RequestBody(
      content =
          @Content(schema = @Schema(description = "Patch to apply to the space.", required = true)))
  public @NotNull @Valid SpaceResponse updateSpace(
      @Valid @BeanParam SpaceFetchRequest request,
      @NotNull(message = "{common.patch.body.required}") JsonNode patch) {
    // FIXME [performance] this code unconditionally fetches the optional field 'preferences',
    //  however this is only needed when the request attempts to patch it
    final SpaceFetchQuery query =
        requestMapper.toFetchQuery(
            new SpaceFetchRequest(
                request.spaceId(),
                new SpaceFetchOptionsDto(Set.of(SpaceFetchOptionalFieldDto.PREFERENCES))),
            null);
    final SpaceDto existingSpace = spaceService.getSpace(query);
    final SpaceUpdateCommand updateCmd = requestMapper.toUpdateCommand(existingSpace, patch);
    final UserIdExt subjectId = authzService.authorizeSpaceUpdate(existingSpace);
    final SpaceFetchOptions fetchOptions =
        requestMapper.toFetchOptions(request.fetchOptions(), subjectId);

    final SpaceDto updatedSpace = spaceService.updateSpace(updateCmd, fetchOptions);

    return toResponse(updatedSpace, fetchOptions);
  }

  @DELETE
  @Path("{id}")
  @Operation(operationId = "deleteSpace", summary = "Delete a space by id.")
  public void deleteLabel(@PathParam("id") String spaceIdString) {
    final SpaceIdExt spaceId =
        idMapper.toDomainThrowingOnInvalid(
            spaceIdString, SpaceIdExt::of, SpaceException::ofNotFound);
    authzService.authorizeSpaceTombstoning(spaceId);
    spaceService.tombstoneSpace(spaceId);
  }

  @GET
  @Path("{id}/capabilities")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(
      operationId = "getSpaceCapabilities",
      summary = "Get capabilities the authenticated user has on a space.")
  public @NotNull @Valid SpaceCapabilitiesDto getSpaceCapabilities(
      @PathParam("id") String spaceIdString,
      @QueryParam("category")
          @Parameter(description = "Set of categories of space capabilities to include.")
          Set<SpaceCapabilityCategoryDto> capabilityCategoriesToInclude) {
    final SpaceCapabilitiesFetchQuery query =
        requestMapper.toCapabilitiesFetchQuery(
            spaceIdString, subject.getId(), capabilityCategoriesToInclude);
    final SpaceCapabilities<DomainCapability> domainCapabilities =
        spaceService.getSpaceDomainCapabilities(query);
    return capabilitiesFactory.constructSpaceCapabilities(
        query.spaceId(), domainCapabilities, query.capabilityCategoriesToInclude());
  }

  @GET
  @Path("{id}/statistics")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getSpaceStatistics", summary = "Fetch statistics of a space.")
  public @NotNull @Valid SpaceStatisticsDto getSpaceStatistics(
      @PathParam("id") @Parameter(description = "Identifier of the space.", required = true)
          String spaceId,
      @Valid @BeanParam SpaceStatisticsFetchRequest request) {
    final SpaceStatisticsFetchQuery query = requestMapper.toStatisticsFetchQuery(spaceId, request);
    final SpaceStatisticsFetchQuery authorizedQuery =
        authzService.authorizeSpaceStatisticsFetchQuery(query);
    return spaceService.getSpaceStatistics(authorizedQuery);
  }

  private @Nonnull SpaceResponse toResponse(
      @Nonnull SpaceDto space, @Nonnull SpaceFetchOptions fetchOptions) {
    return new SpaceResponse(
        space,
        fetchOptions.fieldsToInclude().stream().anyMatch(SpaceFetchOptionalField::isCapability)
            ? capabilitiesFactory.constructSpaceCapabilities(
                space,
                fetchOptions.fieldsToInclude().stream()
                    .map(SpaceCapabilityCategory::fromFetchOptionalField)
                    .flatMap(Optional::stream)
                    .collect(Collectors.toSet()))
            : null);
  }

  private @Nonnull SpacesResponse toResponse(@Nonnull CursoredPageDto<SpaceDto> spacesPage) {
    return new SpacesResponse(spacesPage, capabilitiesFactory.constructSpacesCapabilities());
  }
}
