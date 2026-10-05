/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.label;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.time.Instant;
import org.codeberg.lorenzosm.projectmanager.common.application.EntityDto;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.LabelEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelColor;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelDescription;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelName;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.SpaceIdExt;

public record LabelEntityDtoPartial(
    // non-optional fields
    long id,
    @Nonnull LabelIdExt labelId,
    @Nonnull LabelName name,
    @Nonnull LabelDescription description,
    @Nonnull Instant createdAt,
    @Nullable Instant modifiedAt,
    @Nonnull LabelColor color,
    @Nullable Long parentLabelDbId,
    @Nonnull Byte childrenCount,
    // optional fields
    @Nullable SpaceIdExt spaceId,
    @Nullable LabelIdExt parentLabelId)
    implements EntityDto {

  /** Creates a {@code LabelEntityDto} with non-optional fields set. */
  public @Nonnull LabelEntityDto toSummaryDto() {
    return doToCompleteDtoBuilder().build();
  }

  /** Creates a {@code LabelEntityDto.Builder} with non-optional fields set. */
  public @Nonnull LabelEntityDto.Builder toCompleteDtoBuilder() {
    return doToCompleteDtoBuilder();
  }

  private @Nonnull LabelEntityDto.Builder doToCompleteDtoBuilder() {
    return LabelEntityDto.newBuilder()
        .id(id)
        .labelId(labelId)
        .name(name)
        .description(description)
        .createdAt(createdAt)
        .modifiedAt(modifiedAt)
        .color(color)
        .parentLabelId(parentLabelId)
        .childrenCount(childrenCount);
  }
}
