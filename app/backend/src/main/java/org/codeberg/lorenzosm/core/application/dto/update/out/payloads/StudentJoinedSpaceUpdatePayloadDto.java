/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.update.out.payloads;

import com.fasterxml.jackson.annotation.JsonTypeName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.application.dto.spacemember.out.SpaceRoleDto;
import org.codeberg.lorenzosm.core.application.dto.user.out.UserSummaryDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "StudentJoinedSpaceUpdatePayload",
    description = "Contains information about a student joining a space. Data may be stale.")
@JsonTypeName(StudentJoinedSpaceUpdatePayloadDto.TYPE)
@JsonDeserialize(builder = StudentJoinedSpaceUpdatePayloadDto.Builder.class)
public final class StudentJoinedSpaceUpdatePayloadDto implements UpdatePayloadDto {

  static final String TYPE = "student_joined_space_payload";
  private final UserSummaryDto student;
  private final String spaceMemberId;
  private final SpaceRoleDto role;
  private final String spaceName;
  private final String spaceId;

  private StudentJoinedSpaceUpdatePayloadDto(Builder builder) {
    student = builder.student;
    spaceMemberId = builder.spaceMemberId;
    role = builder.role;
    spaceName = builder.spaceName;
    spaceId = builder.spaceId;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @NotNull UserSummaryDto getStudent() {
    return student;
  }

  public @NotNull String getSpaceMemberId() {
    return spaceMemberId;
  }

  public @NotNull SpaceRoleDto getRole() {
    return role;
  }

  public @NotNull String getSpaceName() {
    return spaceName;
  }

  public @NotNull String getSpaceId() {
    return spaceId;
  }

  @Override
  public @Nonnull String getType() {
    return TYPE;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof StudentJoinedSpaceUpdatePayloadDto)) return false;
    StudentJoinedSpaceUpdatePayloadDto that = (StudentJoinedSpaceUpdatePayloadDto) o;
    return Objects.equals(student, that.student)
        && Objects.equals(spaceMemberId, that.spaceMemberId)
        && role == that.role
        && Objects.equals(spaceName, that.spaceName)
        && Objects.equals(spaceId, that.spaceId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(student, spaceMemberId, role, spaceName, spaceId);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private UserSummaryDto student;
    private String spaceMemberId;
    private SpaceRoleDto role;
    private String spaceName;
    private String spaceId;

    private Builder() {}

    public Builder student(@Nonnull UserSummaryDto student) {
      this.student = student;
      return this;
    }

    public Builder spaceMemberId(@Nonnull String spaceMemberId) {
      this.spaceMemberId = spaceMemberId;
      return this;
    }

    public Builder role(@Nonnull SpaceRoleDto role) {
      this.role = role;
      return this;
    }

    public Builder spaceName(@Nonnull String spaceName) {
      this.spaceName = spaceName;
      return this;
    }

    public Builder spaceId(@Nonnull String spaceId) {
      this.spaceId = spaceId;
      return this;
    }

    public StudentJoinedSpaceUpdatePayloadDto build() {
      return new StudentJoinedSpaceUpdatePayloadDto(this);
    }
  }
}
