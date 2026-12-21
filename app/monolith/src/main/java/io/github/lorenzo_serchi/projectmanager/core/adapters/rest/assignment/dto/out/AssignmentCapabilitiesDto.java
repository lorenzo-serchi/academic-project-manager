/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.assignment.dto.out;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "AssignmentCapabilities",
    description = "Actions a user is able to perform on a given assignment.",
    readOnly = true)
public record AssignmentCapabilitiesDto(
    @Schema(
            description = "Whether the user can create a progress review for the assignment.",
            readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canCreateProgressReview,
    @Schema(description = "Whether the user can create a topic in the assignment.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canCreateTopic,
    @Schema(
            description = "Whether the user can change the progress of the assignment.",
            readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeProgress,
    @Schema(
            description = "Whether the user can change the score of the assignment.",
            readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeScore,
    @Schema(description = "Whether the user can publish the assignment.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canPublish,
    @Schema(description = "Whether the user can unpublish the assignment.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canUnpublish,
    @Schema(description = "Whether the user can add advisors to the assignment.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canAddAdvisors,
    @Schema(
            description = "Whether the user can remove advisors to the assignment.",
            readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canRemoveAdvisors,
    @Schema(description = "Whether the user can delete the assignment.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canDelete) {}
