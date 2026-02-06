/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.label.internal;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.domain.model.label.LabelColor;
import org.codeberg.lorenzosm.core.domain.model.label.LabelDescription;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;
import org.codeberg.lorenzosm.core.domain.model.label.LabelName;

public record LabelEntityDto(
    @Nullable Long id,
    @Nonnull LabelId labelId,
    @Nonnull LabelName name,
    @Nonnull LabelDescription description,
    @Nonnull LabelColor color,
    @Nonnull Integer childrenCount,
    @Nullable LabelId parentLabelId,
    @Nullable Set<LabelEntityDto> childrenLabels)
    implements EntityDto {}
