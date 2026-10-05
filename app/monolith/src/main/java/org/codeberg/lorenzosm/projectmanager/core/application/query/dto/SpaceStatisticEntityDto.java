/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query.dto;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;

public record SpaceStatisticEntityDto(@Nonnull SpaceStatisticType type, @Nonnull Short value) {}
