/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.out.payloads;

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
          value = AssignmentCreatedPayloadDto.TYPE,
          schema = AssignmentCreatedPayloadDto.class),
      @DiscriminatorMapping(
          value = AssignmentProgressReviewedUpdatePayloadDto.TYPE,
          schema = AssignmentProgressReviewedUpdatePayloadDto.class),
      @DiscriminatorMapping(
          value = RequestResolvedUpdatePayloadDto.TYPE,
          schema = RequestResolvedUpdatePayloadDto.class),
      @DiscriminatorMapping(
          value = TeamStatusUpdatePayloadDto.TYPE,
          schema = TeamStatusUpdatePayloadDto.class),
      @DiscriminatorMapping(
          value = StudentJoinedSpaceUpdatePayloadDto.TYPE,
          schema = StudentJoinedSpaceUpdatePayloadDto.class),
      @DiscriminatorMapping(
          value = TaskActionRequestedUpdatePayloadDto.TYPE,
          schema = TaskActionRequestedUpdatePayloadDto.class),
      @DiscriminatorMapping(
          value = TeamActionRequestedUpdatePayloadDto.TYPE,
          schema = TeamActionRequestedUpdatePayloadDto.class),
    },
    oneOf = {
      AssignmentCreatedPayloadDto.class,
      AssignmentProgressReviewedUpdatePayloadDto.class,
      RequestResolvedUpdatePayloadDto.class,
      TeamStatusUpdatePayloadDto.class,
      StudentJoinedSpaceUpdatePayloadDto.class,
      TaskActionRequestedUpdatePayloadDto.class,
      TeamActionRequestedUpdatePayloadDto.class
    })
public sealed interface UpdatePayloadDto extends ApplicationDto
    permits AssignmentCreatedPayloadDto,
        AssignmentProgressReviewedUpdatePayloadDto,
        RequestResolvedUpdatePayloadDto,
        StudentJoinedSpaceUpdatePayloadDto,
        TaskActionRequestedUpdatePayloadDto,
        TeamActionRequestedUpdatePayloadDto,
        TeamStatusUpdatePayloadDto {

  String DISCRIMINATOR_KEY = "type";

  @JsonProperty(DISCRIMINATOR_KEY)
  @Nonnull
  String getType();
}
