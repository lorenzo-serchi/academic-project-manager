/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.command.FaqUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.out.FaqDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;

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
