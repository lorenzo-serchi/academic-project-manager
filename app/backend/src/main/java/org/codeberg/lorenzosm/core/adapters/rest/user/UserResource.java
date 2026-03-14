/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.user;

import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;
import io.quarkiverse.bucket4j.runtime.RateLimited;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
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
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.adapters.rest.user.dto.DeleteUserRequest;
import org.codeberg.lorenzosm.core.adapters.rest.user.dto.GetUserRequest;
import org.codeberg.lorenzosm.core.adapters.rest.user.dto.ListUsersRequest;
import org.codeberg.lorenzosm.core.application.dto.user.in.DeleteUserCommand;
import org.codeberg.lorenzosm.core.application.dto.user.in.GetUserQuery;
import org.codeberg.lorenzosm.core.application.dto.user.in.UpdateUserCommand;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserCursor;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserDto;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.codeberg.lorenzosm.core.application.services.user.UserService;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/users")
@Tag(name = "users")
// FIXME: [portability] use a framework-independent solution
@RateLimited(bucket = "group1")
public class UserResource {

  private final UserService userService;
  private final UserAuthorizationService authorizationService;
  private final UserRequestMapper requestMapper;

  @Inject
  UserResource(
      @Nonnull UserService userService,
      @Nonnull UserAuthorizationService authorizationService,
      @Nonnull UserRequestMapper requestMapper) {
    this.userService = userService;
    this.authorizationService = authorizationService;
    this.requestMapper = requestMapper;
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
  public CursoredPageDto<UserSummaryDto> listUsers(@Valid @BeanParam ListUsersRequest request) {
    final Query<User, UserCursor> query = requestMapper.toQuery(request);

    final Query<User, UserCursor> scopedQuery = authorizationService.authorizeList(query);

    return userService.listUsers(scopedQuery);
  }

  @GET
  @Path("/{id}")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "getUser", summary = "Retrieve a user by id.")
  public UserDto getUser(@Valid @BeanParam GetUserRequest request) {
    final GetUserQuery query = requestMapper.toQuery(request);

    final GetUserQuery authorizedQuery = authorizationService.authorizeGet(query);

    return userService.getUser(authorizedQuery);
  }

  // TODO: use JSON-P instead of com.github.fge.jsonpatch.JsonMergePatch
  @PATCH
  @Path("/{id}")
  @Consumes("application/merge-patch+json")
  @Produces(MediaType.APPLICATION_JSON)
  @Operation(operationId = "updateUser", summary = "Update a user by id.")
  public UserDto update(
      @PathParam(value = "id")
      @Parameter(description = "Identifier of the user.")
      @NotEmpty(message = "{user.update.user_id.blank}")
      @Nonnull String userId,

      @Schema(description = "Patch to apply.")
      @NotNull(message = "{common.patch.body.required}")
      @Nonnull JsonMergePatch jsonMergePatch) {
    final UserDto user = getUser(new GetUserRequest(userId));

    final UpdateUserCommand updateCommand = requestMapper.toCommand(user, jsonMergePatch);

    authorizationService.authorizeUpdate(updateCommand);

    return userService.updateUser(updateCommand);
  }

  @DELETE
  @Path("/{id}")
  @Consumes(MediaType.APPLICATION_JSON)
  @Operation(operationId = "deleteUser", summary = "Delete a user by id.")
  @APIResponse(responseCode = "202", description = "The deletion request will be processed.")
  public Response delete(@Valid @BeanParam DeleteUserRequest request) {
    final DeleteUserCommand command = requestMapper.toCommand(request);

    authorizationService.authorizeDelete(command);

    final boolean success = userService.deleteUser(command);

    if (success) {
      return Response.accepted().build();
    } else {
      return Response.serverError().build();
    }
  }

  @Schema(
      name = "UsersPage",
      description =
          "A cursored page of users. More users may be fetched via cursor-based pagination.")
  abstract static class UsersCursoredPageDto extends CursoredPageDto<UserSummaryDto> {}
}
