/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query.dto;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;

public record SpaceStatisticEntityDto(@Nonnull SpaceStatisticType type, @Nonnull Short value) {}
