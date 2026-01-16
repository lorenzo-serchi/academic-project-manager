/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.label.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.transaction.Transactional;
import org.codeberg.lorenzosm.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.util.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.label.in.GetLabelQuery;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.application.mappers.LabelMapper;
import org.codeberg.lorenzosm.core.application.services.label.LabelService;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.Label.LoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.label.LabelRepository;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelNotFoundException;

@Dependent
public class DefaultLabelService extends AbstractApplicationService<Label> implements LabelService {

  private final LabelRepository labelRepository;
  private final LabelQueryRepository labelQueryRepository;
  private final LabelMapper labelMapper;

  DefaultLabelService(
      @Nonnull LabelRepository labelRepository,
      @Nonnull LabelQueryRepository labelQueryRepository,
      @Nonnull LabelMapper labelMapper) {
    super(labelQueryRepository);
    this.labelRepository = labelRepository;
    this.labelQueryRepository = labelQueryRepository;
    this.labelMapper = labelMapper;
  }

  // TODO: [test] [performance] test that this performs exactly 1 query
  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull LabelDto getLabel(@Nonnull GetLabelQuery query) {
    final Label label =
        labelRepository
            .findById(query.labelId(), LoadStrategy.LOAD_WITH_SPACE_AND_LABELS)
            .orElseThrow(() -> new LabelNotFoundException(query.labelId()));
    return labelMapper.toAppDto(
        label, label.getParentLabel(), label.getChildrenLabels(), label.getSpace().getSpaceId());
  }

  // TODO: [test] [performance] test that this performs exactly 1 query
  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull CursoredPageDto<LabelSummaryDto> listLabels(@Nonnull Query<Label> query) {
    final CursoredPage<LabelEntityDto> labels = labelQueryRepository.findAll(query);
    return labelMapper.toSummaryAppDto(labels);
  }
}
