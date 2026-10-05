/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.out;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.Capability;

public record FaqCapabilities<C extends Capability<?>>(
    @Nonnull C canChangeQuestion,
    @Nonnull C canChangeAnswer,
    @Nonnull C canDraft,
    @Nonnull C canUnDraft,
    @Nonnull C canAddLabels,
    @Nonnull C canRemoveLabels,
    @Nonnull C canTombstone) {}
