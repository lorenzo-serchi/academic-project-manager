/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.label;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.ApplicationService;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.application.dto.label.in.CreateLabelCommand;
import org.codeberg.lorenzosm.core.application.dto.label.in.GetLabelQuery;
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelCursor;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.domain.model.label.Label;

public interface LabelService extends ApplicationService<Label> {

  @Nonnull
  LabelDto createLabel(@Nonnull CreateLabelCommand command);

  @Nonnull
  LabelDto getLabel(@Nonnull GetLabelQuery query);

  @Nonnull
  CursoredPageDto<LabelSummaryDto> listLabels(@Nonnull Query<Label, LabelCursor> query);
}
