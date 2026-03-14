/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.faq;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.ApplicationService;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.application.dto.faq.in.AddLabelToFaqCommand;
import org.codeberg.lorenzosm.core.application.dto.faq.in.CreateFaqCommand;
import org.codeberg.lorenzosm.core.application.dto.faq.in.FaqCursor;
import org.codeberg.lorenzosm.core.application.dto.faq.in.GetFaqQuery;
import org.codeberg.lorenzosm.core.application.dto.faq.out.FaqDto;
import org.codeberg.lorenzosm.core.application.dto.faq.out.FaqSummaryDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;

public interface FaqService extends ApplicationService<Faq> {

  @Nonnull
  FaqDto createFaq(@NotNull CreateFaqCommand createCommand);

  @Nonnull
  FaqDto getFaq(@Nonnull GetFaqQuery query);

  @Nonnull
  CursoredPageDto<FaqSummaryDto> listFaqs(@NotNull Query<Faq, FaqCursor> query);

  @Nonnull
  Set<LabelSummaryDto> addLabelToFaq(@Nonnull AddLabelToFaqCommand command);
}
