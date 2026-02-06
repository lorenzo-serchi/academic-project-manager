/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.out;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "RequestStatus", description = "Status of a request.")
public enum RequestStatusDto implements ApplicationDto {
  PENDING,
  ACCEPTED,
  DENIED,
  CANCELLED;

  @JsonCreator
  public static RequestStatusDto fromJson(String s) {
    return s == null ? null : RequestStatusDto.valueOf(s.toUpperCase());
  }

  @JsonValue
  public String toJson() {
    return name().toLowerCase();
  }
}