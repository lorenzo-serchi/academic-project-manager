/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.query;

import jakarta.annotation.Nonnull;
import java.util.List;
import java.util.Map;
import org.codeberg.lorenzosm.projectmanager.common.application.QueryRepository;
import org.codeberg.lorenzosm.projectmanager.common.application.util.CursoredPage;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.label.in.query.LabelListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.label.in.query.LabelSortRule;
import org.codeberg.lorenzosm.projectmanager.core.application.query.dto.LabelEntityDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;

public interface LabelQueryRepository
    extends QueryRepository<Label, LabelEntityDto, LabelListQuery> {

  @Nonnull
  Map<Long, CursoredPage<LabelEntityDto>> findAllChildrenGroupedByParent(
      @Nonnull Specification<Label> parentSpecification,
      @Nonnull List<LabelSortRule> childrenSortRules,
      int limitPerPage);
}
