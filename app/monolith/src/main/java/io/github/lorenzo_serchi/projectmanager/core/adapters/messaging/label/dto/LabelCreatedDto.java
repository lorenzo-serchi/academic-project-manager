/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.label.dto;

import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.time.Instant;

@JsonTypeName(LabelCreatedDto.TYPE)
public final class LabelCreatedDto extends LabelEventDto {

  static final String TYPE = "LabelCreated";

  public LabelCreatedDto(
      @Nonnull String id, @Nonnull Instant timestamp, @Nonnull String aggregateId) {
    super(id, timestamp, TYPE, aggregateId, null);
  }
}
