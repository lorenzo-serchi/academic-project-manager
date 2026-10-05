/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.in.command.FaqCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.in.command.FaqLabelAssignmentCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.in.command.FaqUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.in.query.FaqFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.in.query.FaqFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.in.query.FaqListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.faq.out.FaqDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.FaqIdExt;

public interface FaqService extends ApplicationService<Faq> {

  @Nonnull
  FaqDto createFaq(@NotNull FaqCreationCommand creationCmd, @Nonnull FaqFetchOptions fetchOptions);

  @Nonnull
  FaqDto updateFaq(@NotNull FaqUpdateCommand updateCmd, @Nonnull FaqFetchOptions fetchOptions);

  void addLabelToFaq(@Nonnull FaqLabelAssignmentCommand labelAssignmentCmd);

  void removeLabelFromFaq(@Nonnull FaqLabelAssignmentCommand labelRemovalCmd);

  void tombstoneFaq(@Nonnull FaqIdExt faqId);

  @Nonnull
  FaqDto getFaq(@Nonnull FaqFetchQuery query);

  @Nonnull
  CursoredPageDto<FaqDto> listFaqs(@NotNull FaqListQuery query);
}
