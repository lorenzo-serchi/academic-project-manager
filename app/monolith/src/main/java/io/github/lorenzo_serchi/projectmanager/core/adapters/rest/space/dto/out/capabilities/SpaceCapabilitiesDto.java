/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.out.capabilities;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NonNullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.OptionalField;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "SpaceCapabilities",
    description = "Actions a user is able to perform on a given space.",
    readOnly = true)
public record SpaceCapabilitiesDto(
    @Schema(
            description =
                "Actions the user is able to perform on the space with respect to membership (optional field).",
            implementation = SpaceMembershipCapabilitiesDto.class,
            readOnly = true)
        @JsonInclude(Include.NON_NULL)
        NonNullableOptionalField<@Valid SpaceMembershipCapabilitiesDto> membershipCapabilities,
    @Schema(
            description =
                "Actions the user is able to perform on the space with respect to its fields (optional field).",
            implementation = SpaceUpdateCapabilitiesDto.class,
            readOnly = true)
        @JsonInclude(Include.NON_NULL)
        NonNullableOptionalField<@Valid SpaceUpdateCapabilitiesDto> updateCapabilities,
    @Schema(
            description = "Whether the user can create a label in the space (optional field).",
            implementation = CapabilityDto.class,
            readOnly = true)
        @JsonInclude(Include.NON_NULL)
        NonNullableOptionalField<@Valid CapabilityDto> canCreateLabel,
    @Schema(
            description =
                "Whether the user can create a drafted task in the space (optional field).",
            implementation = CapabilityDto.class,
            readOnly = true)
        @JsonInclude(Include.NON_NULL)
        NonNullableOptionalField<@Valid CapabilityDto> canCreateDraftedTask,
    @Schema(
            description =
                "Whether the user can create a non-drafted task in the space (optional field).",
            implementation = CapabilityDto.class,
            readOnly = true)
        @JsonInclude(Include.NON_NULL)
        NonNullableOptionalField<@Valid CapabilityDto> canCreateNonDraftedTask,
    @Schema(
            description = "Whether the user can create a team in the space (optional field).",
            implementation = CapabilityDto.class,
            readOnly = true)
        @JsonInclude(Include.NON_NULL)
        NonNullableOptionalField<@Valid CapabilityDto> canCreateTeam,
    @Schema(
            description =
                "Whether the user can create an announcement in the space (optional field).",
            implementation = CapabilityDto.class,
            readOnly = true)
        @JsonInclude(Include.NON_NULL)
        NonNullableOptionalField<@Valid CapabilityDto> canCreateAnnouncement,
    @Schema(
            description = "Whether the user can create a FAQ in the space (optional field).",
            implementation = CapabilityDto.class,
            readOnly = true)
        @JsonInclude(Include.NON_NULL)
        NonNullableOptionalField<@Valid CapabilityDto> canCreateFaq) {

  private SpaceCapabilitiesDto(@Nonnull Builder builder) {
    this(
        builder.membershipCapabilities,
        builder.updateCapabilities,
        builder.canCreateLabel,
        builder.canCreateDraftedTask,
        builder.canCreateNonDraftedTask,
        builder.canCreateTeam,
        builder.canCreateAnnouncement,
        builder.canCreateFaq);
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static class Builder {
    private NonNullableOptionalField<SpaceMembershipCapabilitiesDto> membershipCapabilities;
    private NonNullableOptionalField<SpaceUpdateCapabilitiesDto> updateCapabilities;
    private NonNullableOptionalField<CapabilityDto> canCreateLabel;
    private NonNullableOptionalField<CapabilityDto> canCreateDraftedTask;
    private NonNullableOptionalField<CapabilityDto> canCreateNonDraftedTask;
    private NonNullableOptionalField<CapabilityDto> canCreateTeam;
    private NonNullableOptionalField<CapabilityDto> canCreateAnnouncement;
    private NonNullableOptionalField<CapabilityDto> canCreateFaq;

    private Builder() {}

    public Builder membershipCapabilities(
        @Nonnull SpaceMembershipCapabilitiesDto membershipCapabilities) {
      this.membershipCapabilities = OptionalField.of(membershipCapabilities);
      return this;
    }

    public Builder updateCapabilities(@Nonnull SpaceUpdateCapabilitiesDto updateCapabilities) {
      this.updateCapabilities = OptionalField.of(updateCapabilities);
      return this;
    }

    public Builder canCreateLabel(@Nonnull CapabilityDto canCreateLabel) {
      this.canCreateLabel = OptionalField.of(canCreateLabel);
      return this;
    }

    public Builder canCreateDraftedTask(@Nonnull CapabilityDto canCreateDraftedTask) {
      this.canCreateDraftedTask = OptionalField.of(canCreateDraftedTask);
      return this;
    }

    public Builder canCreateNonDraftedTask(@Nonnull CapabilityDto canCreateNonDraftedTask) {
      this.canCreateNonDraftedTask = OptionalField.of(canCreateNonDraftedTask);
      return this;
    }

    public Builder canCreateTeam(@Nonnull CapabilityDto canCreateTeam) {
      this.canCreateTeam = OptionalField.of(canCreateTeam);
      return this;
    }

    public Builder canCreateAnnouncement(@Nonnull CapabilityDto canCreateAnnouncement) {
      this.canCreateAnnouncement = OptionalField.of(canCreateAnnouncement);
      return this;
    }

    public Builder canCreateFaq(@Nonnull CapabilityDto canCreateFaq) {
      this.canCreateFaq = OptionalField.of(canCreateFaq);
      return this;
    }

    public @Nonnull SpaceCapabilitiesDto build() {
      return new SpaceCapabilitiesDto(this);
    }
  }
}
