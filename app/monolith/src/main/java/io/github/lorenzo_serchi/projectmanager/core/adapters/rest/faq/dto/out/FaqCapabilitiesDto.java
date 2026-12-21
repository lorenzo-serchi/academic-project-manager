/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.out;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "FaqCapabilities",
    description = "Actions a user is able to perform on a given FAQ.",
    readOnly = true)
public record FaqCapabilitiesDto(
    @Schema(description = "Whether the user can change the question of the FAQ.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeQuestion,
    @Schema(description = "Whether the user can change the answer of the FAQ.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canChangeAnswer,
    @Schema(description = "Whether the user can draft the FAQ.", readOnly = true) @Valid @NotNull
        CapabilityDto canDraft,
    @Schema(description = "Whether the user can un-draft the FAQ.", readOnly = true) @Valid @NotNull
        CapabilityDto canUnDraft,
    @Schema(description = "Whether the user can add labels to the FAQ.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canAddLabels,
    @Schema(description = "Whether the user can remove labels from the FAQ.", readOnly = true)
        @Valid
        @NotNull
        CapabilityDto canRemoveLabels,
    @Schema(description = "Whether the user can delete the FAQ.", readOnly = true) @Valid @NotNull
        CapabilityDto canDelete) {}
