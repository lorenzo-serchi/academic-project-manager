/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.inbox.out;

import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.inboxentry.out.UpdateTypeDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "InboxSubscription",
    description = "Represents an inbox's subscription state to a given type of update.")
public record InboxSubscriptionDto(
    @Schema(description = "The type of update this is a subscription of.", readOnly = true) @NotNull
        UpdateTypeDto type,
    @Schema(
            description = "Whether the subscription is active or not.",
            required = true,
            readOnly = true)
        @NotNull
        Boolean active)
    implements ApplicationDto {}
