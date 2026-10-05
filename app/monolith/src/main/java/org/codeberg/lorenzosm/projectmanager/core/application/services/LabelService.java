/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.label.in.command.LabelCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.label.in.command.LabelUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.label.in.query.LabelFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.label.in.query.LabelFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.label.in.query.LabelListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.label.out.LabelCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.label.out.LabelDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.LabelIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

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
