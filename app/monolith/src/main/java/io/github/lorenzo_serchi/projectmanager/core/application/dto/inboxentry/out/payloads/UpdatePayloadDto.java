/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.out.payloads;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeInfo.As;
import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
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
          value = AnnouncementCreatedUpdatePayloadDto.TYPE,
          schema = AnnouncementCreatedUpdatePayloadDto.class),
      @DiscriminatorMapping(
          value = AssignmentCreatedUpdatePayloadDto.TYPE,
          schema = AssignmentCreatedUpdatePayloadDto.class),
      @DiscriminatorMapping(
          value = AssignmentProgressReviewedUpdatePayloadDto.TYPE,
          schema = AssignmentProgressReviewedUpdatePayloadDto.class),
      @DiscriminatorMapping(
          value = RequestResolvedUpdatePayloadDto.TYPE,
          schema = RequestResolvedUpdatePayloadDto.class),
      @DiscriminatorMapping(value = TeamPayloadDto.TYPE, schema = TeamPayloadDto.class),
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
      AnnouncementCreatedUpdatePayloadDto.class,
      AssignmentCreatedUpdatePayloadDto.class,
      AssignmentProgressReviewedUpdatePayloadDto.class,
      RequestResolvedUpdatePayloadDto.class,
      TeamPayloadDto.class,
      StudentJoinedSpaceUpdatePayloadDto.class,
      TaskActionRequestedUpdatePayloadDto.class,
      TeamActionRequestedUpdatePayloadDto.class
    })
public sealed interface UpdatePayloadDto extends ApplicationDto
    permits AnnouncementCreatedUpdatePayloadDto,
        AssignmentCreatedUpdatePayloadDto,
        AssignmentProgressReviewedUpdatePayloadDto,
        RequestResolvedUpdatePayloadDto,
        StudentJoinedSpaceUpdatePayloadDto,
        TaskActionRequestedUpdatePayloadDto,
        TeamActionRequestedUpdatePayloadDto,
        TeamPayloadDto {

  String DISCRIMINATOR_KEY = "type";

  @JsonProperty(DISCRIMINATOR_KEY)
  @Nonnull
  String type();
}
