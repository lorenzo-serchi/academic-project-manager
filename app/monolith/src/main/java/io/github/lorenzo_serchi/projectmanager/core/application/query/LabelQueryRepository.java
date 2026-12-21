/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import jakarta.annotation.Nonnull;
import java.util.List;
import java.util.Map;
import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;

public interface LabelQueryRepository
    extends QueryRepository<Label, LabelEntityDto, LabelListQuery> {

  @Nonnull
  Map<Long, CursoredPage<LabelEntityDto>> findAllChildrenGroupedByParent(
      @Nonnull Specification<Label> parentSpecification,
      @Nonnull List<LabelSortRule> childrenSortRules,
      int limitPerPage);
}
