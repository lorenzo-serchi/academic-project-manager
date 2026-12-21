/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.command.LabelCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.command.LabelUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public interface LabelService extends ApplicationService<Label> {

  @Nonnull
  LabelDto createLabel(
      @Nonnull LabelCreationCommand creationCmd, @Nonnull LabelFetchOptions fetchOptions);

  @Nonnull
  LabelDto updateLabel(
      @Nonnull LabelUpdateCommand updateCmd, @Nonnull LabelFetchOptions fetchOptions);

  void tombstoneLabel(@Nonnull LabelIdExt labelId);

  @Nonnull
  LabelDto getLabel(@Nonnull LabelFetchQuery query);

  @Nonnull
  CursoredPageDto<LabelDto> listLabels(@Nonnull LabelListQuery query);

  @Nonnull
  LabelCapabilities<DomainCapability> getLabelDomainCapabilities(
      @Nonnull LabelIdExt labelId, @Nullable UserIdExt userId);
}
