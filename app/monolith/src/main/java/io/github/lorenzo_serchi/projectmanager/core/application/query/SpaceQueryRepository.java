/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.HeadlineOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.in.query.SpaceListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.SpaceEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;

public interface SpaceQueryRepository
    extends QueryRepository<Space, SpaceEntityDto, SpaceListQuery> {

  int DEFAULT_DESCRIPTION_SUMMARY_CUTOFF = 250;
  HeadlineOptions DEFAULT_DESCRIPTION_HEADLINE_OPTIONS = HeadlineOptions.ofDefault();
}
