/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.label.internal;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.transaction.Transactional;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.AbstractApplicationService;
import org.codeberg.lorenzosm.common.application.annotations.MapPersistenceExceptions;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy.NoLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.label.in.CreateLabelCommand;
import org.codeberg.lorenzosm.core.application.dto.label.in.GetLabelQuery;
import org.codeberg.lorenzosm.core.application.dto.label.in.LabelCursor;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelDto;
import org.codeberg.lorenzosm.core.application.dto.label.out.LabelSummaryDto;
import org.codeberg.lorenzosm.core.application.mappers.LabelMapper;
import org.codeberg.lorenzosm.core.application.services.label.LabelService;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.Label.LoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.label.LabelRepository;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceNotFoundException;
import org.codeberg.lorenzosm.core.domain.services.LabelDomainService;

@Dependent
public class DefaultLabelService extends AbstractApplicationService<Label> implements LabelService {

  private final SpaceRepository spaceRepository;
  private final LabelRepository labelRepository;
  private final LabelQueryRepository labelQueryRepository;
  private final LabelMapper labelMapper;
  private final LabelDomainService labelDomainService;

  DefaultLabelService(
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull LabelRepository labelRepository,
      @Nonnull LabelQueryRepository labelQueryRepository,
      @Nonnull LabelMapper labelMapper,
      @Nonnull LabelDomainService labelDomainService) {
    super(labelQueryRepository);
    this.spaceRepository = spaceRepository;
    this.labelRepository = labelRepository;
    this.labelQueryRepository = labelQueryRepository;
    this.labelMapper = labelMapper;
    this.labelDomainService = labelDomainService;
  }

  @Transactional
  @MapPersistenceExceptions
  @Override
  public @Nonnull LabelDto createLabel(@Nonnull CreateLabelCommand createLabelCommand) {
    final Space space =
        spaceRepository
            .findById(createLabelCommand.spaceId(), NoLoadStrategy.instance())
            .orElseThrow(() -> new SpaceNotFoundException(createLabelCommand.spaceId()));

    Label parentLabel = null;
    if (createLabelCommand.parentLabelId() != null) {
      parentLabel =
          labelRepository
              .findByIdsInSpace(
                  Set.of(createLabelCommand.parentLabelId()),
                  space.getSpaceId(),
                  NoLoadStrategy.instance())
              .stream()
              .findFirst()
              // FIXME: this may be confusing for the client... The parent label may exist, just not
              // in the target space.
              .orElseThrow(() -> new LabelNotFoundException(createLabelCommand.parentLabelId()));
    }

    final Label label =
        labelDomainService.createLabel(
            space,
            createLabelCommand.name(),
            createLabelCommand.description(),
            createLabelCommand.color(),
            parentLabel);

    labelRepository.add(label);

    return labelMapper.toAppDto(
        label, label.getParentLabel(), label.getChildrenLabels(), space.getSpaceId());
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
  public @Nonnull CursoredPageDto<LabelSummaryDto> listLabels(
      @Nonnull Query<Label, LabelCursor> query) {
    final CursoredPage<LabelEntityDto> labels = labelQueryRepository.findAll(query);
    return labelMapper.toListableAppDtos(labels);
  }
}
