/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers.request;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.spi.CDI;
import java.util.ArrayList;
import java.util.List;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.common.util.pagination.Cursor;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestDto;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.AssignmentProgressReviewRequestEntityDto;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.RequestEntityDto;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.TaskAssignmentRequestEntityDto;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.TeamJoinRequestEntityDto;
import org.codeberg.lorenzosm.core.application.services.request.internal.dto.TeamVerificationRequestEntityDto;
import org.codeberg.lorenzosm.core.domain.model.request.AssignmentProgressReviewRequest;
import org.codeberg.lorenzosm.core.domain.model.request.Request;
import org.codeberg.lorenzosm.core.domain.model.request.TaskAssignmentRequest;
import org.codeberg.lorenzosm.core.domain.model.request.TeamJoinRequest;
import org.codeberg.lorenzosm.core.domain.model.request.TeamVerificationRequest;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Dependent
public class RequestMapper {

  private final CursorMapper cursorMapper;

  RequestMapper(@Nonnull CursorMapper cursorMapper) {
    this.cursorMapper = cursorMapper;
  }

  // FIXME: [maintainability] this is not an exhaustive switch
  public @Nonnull RequestDto toAppDto(
      @Nonnull Request request,
      @Nonnull SpaceId spaceId,
      @Nonnull User requesterUser,
      @Nullable User reviewerUser) {
    return switch (request) {
      case AssignmentProgressReviewRequest assignmentProgressReviewRequest ->
          CDI.current()
              .select(AssignmentProgressReviewRequestMapper.class)
              .get()
              .toAppDto(assignmentProgressReviewRequest, spaceId, requesterUser, reviewerUser);
      case TaskAssignmentRequest taskAssignmentRequest ->
          CDI.current()
              .select(TaskAssignmentRequestMapper.class)
              .get()
              .toAppDto(taskAssignmentRequest, spaceId, requesterUser, reviewerUser);
      case TeamJoinRequest teamJoinRequest ->
          CDI.current()
              .select(TeamJoinRequestMapper.class)
              .get()
              .toAppDto(teamJoinRequest, spaceId, requesterUser, reviewerUser);
      case TeamVerificationRequest teamVerificationRequest ->
          CDI.current()
              .select(TeamVerificationRequestMapper.class)
              .get()
              .toAppDto(teamVerificationRequest, spaceId, requesterUser, reviewerUser);
      default -> throw new IllegalStateException("Unexpected value: " + request);
    };
  }

  public @Nonnull CursoredPageDto<RequestDto> toListableAppDtos(
      @Nonnull CursoredPage<RequestEntityDto> entityDtos) {
    final var appDtoPage = CursoredPageDto.<RequestDto>newBuilder();

    final List<RequestDto> appDtos = new ArrayList<>();
    for (RequestEntityDto entityDto : entityDtos.getData()) {
      final RequestDto appDto = toListableAppDto(entityDto);
      appDtos.add(appDto);
    }
    appDtoPage.data(appDtos);

    final Cursor prevCursor = entityDtos.prevCursor();
    if (prevCursor != null) {
      appDtoPage.prevCursor(cursorMapper.toBase64UrlString(prevCursor));
    }

    final Cursor nextCursor = entityDtos.nextCursor();
    if (nextCursor != null) {
      appDtoPage.nextCursor(cursorMapper.toBase64UrlString(nextCursor));
    }

    return appDtoPage.build();
  }

  private @Nonnull RequestDto toListableAppDto(@Nonnull RequestEntityDto entityDto) {
    return switch (entityDto) {
      case AssignmentProgressReviewRequestEntityDto assignmentProgressReviewRequestEntityDto ->
          CDI.current()
              .select(AssignmentProgressReviewRequestMapper.class)
              .get()
              .toListableAppDto(assignmentProgressReviewRequestEntityDto);
      case TaskAssignmentRequestEntityDto taskAssignmentRequestEntityDto ->
          CDI.current()
              .select(TaskAssignmentRequestMapper.class)
              .get()
              .toListableAppDto(taskAssignmentRequestEntityDto);
      case TeamJoinRequestEntityDto teamJoinRequestEntityDto ->
          CDI.current()
              .select(TeamJoinRequestMapper.class)
              .get()
              .toListableAppDto(teamJoinRequestEntityDto);
      case TeamVerificationRequestEntityDto teamVerificationRequestEntityDto ->
          CDI.current()
              .select(TeamVerificationRequestMapper.class)
              .get()
              .toListableAppDto(teamVerificationRequestEntityDto);
    };
  }
}
