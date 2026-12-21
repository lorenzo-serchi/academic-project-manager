/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.user.dto.out;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "UserCapabilities",
    description = "Actions a user is able to perform on a given user.",
    readOnly = true)
public record UserCapabilitiesDto(
    @Schema(description = "Whether the user can change the summary field.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeSummary,
    @Schema(description = "Whether the user can change the about field.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeAbout,
    @Schema(description = "Whether the user can change the profile picture.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeProfilePicture,
    @Schema(description = "Whether the user can change the contact email.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeContactEmail,
    @Schema(description = "Whether the user can change the contact phone number.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeContactPhoneNumber) {}
