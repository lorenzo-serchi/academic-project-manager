/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.task.dto.out;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TaskCapabilities",
    description = "Actions a user is able to perform on a given task.",
    readOnly = true)
public record TaskCapabilitiesDto(
    @Schema(description = "Whether the user can modify the title of the task.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeTitle,
    @Schema(description = "Whether the user can modify the statement of the task.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeStatement,
    @Schema(description = "Whether the user can draft the task.", readOnly = true) @Valid @NotNull
        CapabilityDto canDraft,
    @Schema(description = "Whether the user can un-draft the task.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canUnDraft,
    @Schema(description = "Whether the user can request the task.", readOnly = true) @NotNull @Valid
        CapabilityDto canRequest,
    @Schema(description = "Whether the user can assign labels to the task.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canAddLabels,
    @Schema(description = "Whether the user can remove labels from the task.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canRemoveLabels,
    @Schema(description = "Whether the user can delete the task.", readOnly = true) @NotNull @Valid
        CapabilityDto canDelete,
    @Schema(description = "Whether the task is assignable.", readOnly = true) @NotNull @Valid
        CapabilityDto canAssign) {}
