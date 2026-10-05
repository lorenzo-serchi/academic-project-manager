/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query;

import org.codeberg.lorenzosm.projectmanager.common.application.QueryRepository;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.in.HeadlineOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.space.in.query.SpaceListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.SpaceEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;

public interface SpaceQueryRepository
    extends QueryRepository<Space, SpaceEntityDto, SpaceListQuery> {

  int DEFAULT_DESCRIPTION_SUMMARY_CUTOFF = 250;
  HeadlineOptions DEFAULT_DESCRIPTION_HEADLINE_OPTIONS = HeadlineOptions.ofDefault();
}
