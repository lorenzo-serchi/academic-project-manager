/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.application.mappers.AbstractMapperImpl;
import org.codeberg.lorenzosm.common.application.mappers.CursorMapper;
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelCursor;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.application.services.label.internal.LabelEntityDto;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;

@Dependent
public class LabelMapper extends AbstractMapperImpl<LabelEntityDto, LabelSummaryDto> {

  LabelMapper(@Nonnull CursorMapper<Label, LabelCursor> cursorMapper) {
    super(cursorMapper);
  }

  public @Nonnull LabelDto toAppDto(
      @Nonnull Label label,
      @Nullable Label parentLabel,
      @Nonnull Set<Label> childrenLabels,
      @Nonnull SpaceId spaceId) {
    final var labelDto = LabelDto.newBuilder();

    // map description
    if (label.getDescription() != null) {
      labelDto.description(label.getDescription().getText());
    }

    // map parent label
    if (parentLabel != null) {
      labelDto.parentLabel(toSummaryAppDto(parentLabel));
    }

    // map children labels
    final Set<LabelSummaryDto> childrenLabelSummaries = new HashSet<>();
    for (Label childLabel : childrenLabels) {
      childrenLabelSummaries.add(toSummaryAppDto(childLabel));
    }
    labelDto.childrenLabels(childrenLabelSummaries);

    // map remaining fields
    return labelDto
        .id(label.getLabelId().asString())
        .spaceId(spaceId.asString())
        .name(label.getName().getText())
        .createdAt(label.getCreatedAt())
        .modifiedAt(label.getModifiedAt())
        .color(label.getColor().getRgbHex())
        .build();
  }

  public @Nonnull LabelSummaryDto toSummaryAppDto(@Nonnull Label label) {
    return LabelSummaryDto.newBuilder()
        .id(label.getLabelId().asString())
        .name(label.getName().getText())
        .description(label.getDescription().getText())
        .color(label.getColor().getRgbHex())
        .childrenCount(label.getChildrenCount())
        .build();
  }

  @Override
  public @Nonnull LabelSummaryDto toListableAppDto(@Nonnull LabelEntityDto labelEntityDto) {
    return LabelSummaryDto.newBuilder()
        .id(labelEntityDto.labelId().asString())
        .name(labelEntityDto.name().getText())
        .description(labelEntityDto.description().getText())
        .color(labelEntityDto.color().getRgbHex())
        .childrenCount(labelEntityDto.childrenCount())
        .parentLabelId(
            labelEntityDto.parentLabelId() != null
                ? labelEntityDto.parentLabelId().asString()
                : null)
        .childrenLabels(
            labelEntityDto.childrenLabels() != null
                ? labelEntityDto.childrenLabels().stream()
                    .map(this::toListableAppDto)
                    .collect(Collectors.toSet())
                : null)
        .build();
  }
}
