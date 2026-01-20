/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers.request;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.core.application.dto.request.out.RequestStatusDto;
import org.codeberg.lorenzosm.core.domain.model.request.RequestStatus;

@Dependent
public class RequestStatusMapper {

  public RequestStatusDto toAppDto(@Nonnull RequestStatus status) {
    return switch (status) {
      case PENDING -> RequestStatusDto.PENDING;
      case ACCEPTED -> RequestStatusDto.ACCEPTED;
      case DENIED -> RequestStatusDto.DENIED;
      case CANCELLED -> RequestStatusDto.CANCELLED;
    };
  }

  public RequestStatus toDomain(@Nonnull RequestStatusDto statusDto) {
    return switch (statusDto) {
      case PENDING -> RequestStatus.PENDING;
      case ACCEPTED -> RequestStatus.ACCEPTED;
      case DENIED -> RequestStatus.DENIED;
      case CANCELLED -> RequestStatus.CANCELLED;
    };
  }
}
