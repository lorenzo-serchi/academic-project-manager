/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.mappers.request;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out.RequestStatusDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestStatus;

@ApplicationScoped
public class RequestStatusMapper {

  public RequestStatusDto toAppDto(@Nonnull RequestStatus status) {
    return switch (status) {
      case PENDING -> RequestStatusDto.PENDING;
      case ACCEPTED -> RequestStatusDto.ACCEPTED;
      case DENIED -> RequestStatusDto.DENIED;
      case CANCELED -> RequestStatusDto.CANCELLED;
    };
  }

  public RequestStatus toDomain(@Nonnull RequestStatusDto statusDto) {
    return switch (statusDto) {
      case PENDING -> RequestStatus.PENDING;
      case ACCEPTED -> RequestStatus.ACCEPTED;
      case DENIED -> RequestStatus.DENIED;
      case CANCELLED -> RequestStatus.CANCELED;
    };
  }
}
