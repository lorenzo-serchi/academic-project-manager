/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.out;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeInfo.As;
import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.DiscriminatorMapping;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = As.EXISTING_PROPERTY,
    property = UpdatePayloadDto.DISCRIMINATOR_KEY)
@Schema(
    name = "UpdatePayload",
    description = "Payload for an update containing additional (possibly stale) information.",
    discriminatorProperty = UpdatePayloadDto.DISCRIMINATOR_KEY,
    discriminatorMapping = {
      @DiscriminatorMapping(
          value = AssignmentProgressReviewedUpdatePayloadDto.TYPE,
          schema = AssignmentProgressReviewedUpdatePayloadDto.class),
      @DiscriminatorMapping(
          value = RequestResolvedUpdatePayloadDto.TYPE,
          schema = RequestResolvedUpdatePayloadDto.class),
      @DiscriminatorMapping(
          value = StatusUpdatePayloadDto.TYPE,
          schema = StatusUpdatePayloadDto.class),
      @DiscriminatorMapping(
          value = StudentJoinedSpaceUpdatePayloadDto.TYPE,
          schema = StudentJoinedSpaceUpdatePayloadDto.class),
      @DiscriminatorMapping(
          value = TaskActionRequestedUpdatePayloadDto.TYPE,
          schema = TaskActionRequestedUpdatePayloadDto.class),
      @DiscriminatorMapping(
          value = TeamActionRequestedUpdatePayloadDto.TYPE,
          schema = TeamActionRequestedUpdatePayloadDto.class),
      @DiscriminatorMapping(
          value = TeamAssignedUpdatePayloadDto.TYPE,
          schema = TeamAssignedUpdatePayloadDto.class),
    },
    oneOf = {
      AssignmentProgressReviewedUpdatePayloadDto.class,
      RequestResolvedUpdatePayloadDto.class,
      StatusUpdatePayloadDto.class,
      StudentJoinedSpaceUpdatePayloadDto.class,
      TaskActionRequestedUpdatePayloadDto.class,
      TeamActionRequestedUpdatePayloadDto.class,
      TeamAssignedUpdatePayloadDto.class
    })
public sealed interface UpdatePayloadDto extends ApplicationDto
    permits AssignmentProgressReviewedUpdatePayloadDto,
        RequestResolvedUpdatePayloadDto,
        StatusUpdatePayloadDto,
        StudentJoinedSpaceUpdatePayloadDto,
        TaskActionRequestedUpdatePayloadDto,
        TeamActionRequestedUpdatePayloadDto,
        TeamAssignedUpdatePayloadDto {

  String DISCRIMINATOR_KEY = "type";

  @JsonProperty(DISCRIMINATOR_KEY)
  @Nonnull
  String getType();
}
