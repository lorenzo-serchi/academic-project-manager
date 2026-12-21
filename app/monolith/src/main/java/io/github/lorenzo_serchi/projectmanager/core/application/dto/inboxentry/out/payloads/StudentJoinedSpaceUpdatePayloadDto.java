/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.out.payloads;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;
import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.out.SpaceRoleDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out.UserDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "StudentJoinedSpaceUpdatePayload",
    description = "Contains information about a student joining a space. Data may be stale.")
@JsonTypeName(StudentJoinedSpaceUpdatePayloadDto.TYPE)
public final class StudentJoinedSpaceUpdatePayloadDto implements UpdatePayloadDto {

  public static final String STUDENT_KEY = "student";
  public static final String SPACE_MEMBER_ID_KEY = "spaceMemberId";
  public static final String ROLE_KEY = "role";
  public static final String SPACE_NAME_KEY = "spaceName";
  public static final String SPACE_ID_KEY = "spaceId";

  static final String TYPE = "student_joined_space_payload";

  @Schema(description = "User information of the student that joined the space.", readOnly = true)
  @JsonProperty(STUDENT_KEY)
  private final @NotNull UserDto student;

  @Schema(description = "Identifier of the newly created space member.", readOnly = true)
  @JsonProperty(SPACE_MEMBER_ID_KEY)
  private final @NotNull String spaceMemberId;

  @Schema(description = "Role of the newly created space member.", readOnly = true)
  @JsonProperty(ROLE_KEY)
  private final @NotNull SpaceRoleDto role;

  @Schema(description = "Name of the joined space.", readOnly = true)
  @JsonProperty(SPACE_NAME_KEY)
  private final @NotNull String spaceName;

  @Schema(description = "Identifier of the joined space.", readOnly = true)
  @JsonProperty(SPACE_ID_KEY)
  private final @NotNull String spaceId;

  private StudentJoinedSpaceUpdatePayloadDto(@Nonnull Builder builder) {
    student = builder.student;
    spaceMemberId = builder.spaceMemberId;
    role = builder.role;
    spaceName = builder.spaceName;
    spaceId = builder.spaceId;
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull UserDto student() {
    return student;
  }

  public @Nonnull String spaceMemberId() {
    return spaceMemberId;
  }

  public @Nonnull SpaceRoleDto role() {
    return role;
  }

  public @Nonnull String spaceName() {
    return spaceName;
  }

  public @Nonnull String spaceId() {
    return spaceId;
  }

  @Override
  public @Nonnull String type() {
    return TYPE;
  }

  @Override
  public int hashCode() {
    return Objects.hash(student, spaceMemberId, role, spaceName, spaceId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof StudentJoinedSpaceUpdatePayloadDto that)) return false;
    return Objects.equals(student, that.student)
        && Objects.equals(spaceMemberId, that.spaceMemberId)
        && role == that.role
        && Objects.equals(spaceName, that.spaceName)
        && Objects.equals(spaceId, that.spaceId);
  }

  public static final class Builder {

    private UserDto student;
    private String spaceMemberId;
    private SpaceRoleDto role;
    private String spaceName;
    private String spaceId;

    private Builder() {}

    public Builder student(@Nonnull UserDto student) {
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

    public @Nonnull StudentJoinedSpaceUpdatePayloadDto build() {
      return new StudentJoinedSpaceUpdatePayloadDto(this);
    }
  }
}
