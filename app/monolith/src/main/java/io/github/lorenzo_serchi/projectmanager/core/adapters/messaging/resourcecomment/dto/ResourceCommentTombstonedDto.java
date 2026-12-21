/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.messaging.resourcecomment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.AbstractDomainEventDto;

@JsonTypeName(ResourceCommentCreatedDto.TYPE)
public final class ResourceCommentTombstonedDto extends ResourceCommentEventDto {

  static final String TYPE = "ResourceCommentTombstoned";

  public ResourceCommentTombstonedDto(
      @Nonnull String id,
      @JsonProperty(AbstractDomainEventDto.AGGREGATE_ID_KEY) @Nonnull String aggregateId,
      @Nonnull Instant timestamp) {
    super(id, timestamp, TYPE, aggregateId, null);
  }
}
