/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user;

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
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.in.query.UserFetchRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.in.query.UserListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.out.UserResponse;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.command.UserUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UsersCursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.UserService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("users")
@Tag(name = "users")
// TODO [portability] [production] use a framework-independent solution
@RateLimited(bucket = "user_light")
@RateLimited(bucket = "total_light")
public class UserResource {

  private final UserService userService;
  private final UserAuthorizationService authorizationService;
  private final UserRequestMapper requestMapper;
  private final UserCapabilitiesFactory capabilitiesFactory;
  private final UserIdentity subject;
  private final IdMapper idMapper;

  @Inject
  public UserResource(
      @Nonnull UserService userService,
      @Nonnull UserAuthorizationService authorizationService,
      @Nonnull UserRequestMapper requestMapper,
      @Nonnull UserCapabilitiesFactory capabilitiesFactory,
      @Nonnull UserIdentity subject,
      @Nonnull IdMapper idMapper) {
    this.userService = userService;
    this.authorizationService = authorizationService;
    this.requestMapper = requestMapper;
    this.capabilitiesFactory = capabilitiesFactory;
    this.subject = subject;
    this.idMapper = idMapper;
  }

  @GET
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "listUsers", summary = "List users matching specified filters.")
  @APIResponse(
      responseCode = "200",
      description = "The requested page of users.",
      content =
          @Content(
              mediaType = MediaType.APPLICATION_JSON,
              schema = @Schema(implementation = UsersCursoredPageDto.class)))
  public @NotNull CursoredPageDto<@Valid UserDto> listUsers(
      @Valid @BeanParam UserListRequest request) {
    final UserListQuery query = requestMapper.toListQuery(request);
    final UserListQuery scopedQuery = authorizationService.authorizeUserListQuery(query);
    return userService.listUsers(scopedQuery);
  }

  @GET
  @Path("{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getUser", summary = "Fetch a user by id.")
  public @NotNull @Valid UserResponse getUser(@Valid @BeanParam UserFetchRequest request) {
    final UserFetchQuery query = requestMapper.toFetchQuery(request, subject.getId());
    final UserFetchQuery authorizedQuery = authorizationService.authorizeUserFetchQuery(query);
    final UserDto user = userService.getUser(authorizedQuery);
    return toResponse(user, authorizedQuery.fetchOptions());
  }

  @PATCH
  @Path("{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateUser", summary = "Update a user by id.")
  @RequestBody(
      content =
          @Content(schema = @Schema(description = "Patch to apply to the user.", required = true)))
  public @NotNull @Valid UserResponse updateUser(
      @Valid @BeanParam UserFetchRequest request,
      @NotNull(message = "{common.patch.body.required}") JsonNode patch) {
    final UserFetchQuery query = requestMapper.toFetchQuery(request.userId());
    final UserDto existingUser = userService.getUser(query);
    final UserUpdateCommand updateCmd = requestMapper.toUpdateCommand(existingUser, patch);
    final UserIdExt subjectId = authorizationService.authorizeUserUpdate(updateCmd);
    // FIXME [api] the fetch options NEED to include the potentially optional field that is being
    //  set with the patch (obv, if its set to null -> don't include - per RFC) (do everywhere)
    // FIXME [security] the fetch options must pass through the authorization service (to filter
    //  out unauthorized fields)
    final UserFetchOptions fetchOptions =
        requestMapper.toFetchOptions(request.fetchOptions(), subjectId);

    final UserDto updatedUser = userService.updateUser(updateCmd, fetchOptions);

    return toResponse(updatedUser, fetchOptions);
  }

  @DELETE
  @Path("{id}")
  @Consumes(MediaType.APPLICATION_JSON)
  @Operation(operationId = "deleteUser", summary = "Delete a user by id.")
  @APIResponse(responseCode = "202", description = "The deletion request will be processed.")
  public Response deleteUser(@PathParam("id") String userIdString) {
    final UserIdExt userId =
        idMapper.toDomainThrowingOnInvalid(userIdString, UserIdExt::of, UserException::ofNotFound);
    authorizationService.authorizeUserTombstoning(userId);
    final boolean success = userService.tombstoneUser(userId);
    if (success) {
      return Response.accepted().build();
    } else {
      return Response.serverError().build();
    }
  }

  private @Nonnull UserResponse toResponse(
      @Nonnull UserDto user, @Nonnull UserFetchOptions fetchOptions) {
    return new UserResponse(
        user,
        fetchOptions.fieldsToInclude().contains(UserFetchOptionalField.CAPABILITIES)
            ? capabilitiesFactory.constructUserCapabilities(user)
            : null);
  }
}
