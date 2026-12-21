/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static java.util.Collections.emptySet;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelDbIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsAncestorOf;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsDescendantOf;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.spaceOfStatisticIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticSpecification.statisticTypeIs;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.AbstractApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.LockType;
import io.github.lorenzo_serchi.projectmanager.common.application.MapPersistenceExceptions;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.application.util.NonNullableUpdate;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Locking;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.command.LabelCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.command.LabelUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelFetchOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelDto;
import io.github.lorenzo_serchi.projectmanager.core.application.mappers.LabelMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.query.LabelQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.LabelService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label.LabelLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelColor;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.events.LabelEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.LabelDomainService;

@Dependent
public class DefaultLabelService extends AbstractApplicationService<Label> implements LabelService {

  private final Clock clock;
  private final SpaceRepository spaceRepository;
  private final SpaceStatisticRepository spaceStatisticRepository;
  private final LabelRepository labelRepository;
  private final LabelQueryRepository labelQueryRepository;
  private final LabelMapper labelMapper;
  private final LabelDomainService labelDomainService;
  private final LabelEventPublisher eventPublisher;

  @Inject
  DefaultLabelService(
      @Nonnull Clock clock,
      @Nonnull SpaceRepository spaceRepository,
      @Nonnull SpaceStatisticRepository spaceStatisticRepository,
      @Nonnull LabelRepository labelRepository,
      @Nonnull LabelQueryRepository labelQueryRepository,
      @Nonnull LabelMapper labelMapper,
      @Nonnull LabelDomainService labelDomainService,
      @Nonnull LabelEventPublisher eventPublisher) {
    super(labelRepository);
    this.clock = clock;
    this.spaceRepository = spaceRepository;
    this.spaceStatisticRepository = spaceStatisticRepository;
    this.labelRepository = labelRepository;
    this.labelQueryRepository = labelQueryRepository;
    this.labelMapper = labelMapper;
    this.labelDomainService = labelDomainService;
    this.eventPublisher = eventPublisher;
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull LabelDto createLabel(
      @Nonnull LabelCreationCommand creationCmd, @Nonnull LabelFetchOptions fetchOptions) {
    final Space space =
        spaceRepository
            .loadById(creationCmd.spaceId())
            .orElseThrow(() -> SpaceException.ofNotFound(creationCmd.spaceId()));
    space.setLoadedStats(
        spaceStatisticRepository.loadAll(
            spaceOfStatisticIs(space).and(statisticTypeIs(SpaceStatisticType.LABELS))));
    final Label parentLabel =
        creationCmd.parentLabelId() != null
            ? labelRepository
                .loadById(
                    creationCmd.parentLabelId(),
                    Loading.with(LabelLoadableField.SPACE).lockingWith(LockType.OPTIMISTIC).build())
                .orElseThrow(() -> LabelException.ofNotFound(creationCmd.parentLabelId()))
            : null;

    final Label label =
        labelDomainService.createLabel(
            space,
            creationCmd.name(),
            creationCmd.description(),
            creationCmd.color(),
            parentLabel,
            clock.instant());

    eventPublisher.publish(label.extractDomainEvents());

    return constructDto(label, fetchOptions);
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull LabelDto updateLabel(
      @Nonnull LabelUpdateCommand updateCmd, @Nonnull LabelFetchOptions fetchOptions) {
    final Label label =
        loadLabel(
            updateCmd.labelId(),
            fetchOptions,
            Loading.with(updateCmd.name() != null ? Set.of(LabelLoadableField.PARENT) : emptySet())
                .lockingWith(updateCmd.name() != null ? LockType.OPTIMISTIC : LockType.NONE)
                .build());
    final Instant now = clock.instant();

    final NonNullableUpdate<LabelName> nameUpdate = updateCmd.name();
    if (nameUpdate != null) {
      // FIXME [performance] descendants are loaded to update the materialized path and depth,
      //  however this could be done with an atomic UPDATE instead.
      //  With the current approach, there is more likely-hood of contention.
      final Set<Label> descendants =
          labelRepository.loadAll(
              labelIsDescendantOf(labelIs(label)), Locking.with(LockType.OPTIMISTIC));
      labelDomainService.changeLabelName(label, descendants, nameUpdate.get(), now);
    }
    final NonNullableUpdate<LabelDescription> descriptionUpdate = updateCmd.description();
    if (descriptionUpdate != null) {
      labelDomainService.changeLabelDescription(label, descriptionUpdate.get(), now);
    }
    final NonNullableUpdate<LabelColor> colorUpdate = updateCmd.color();
    if (colorUpdate != null) {
      labelDomainService.changeLabelColor(label, colorUpdate.get(), now);
    }

    eventPublisher.publish(label.extractDomainEvents());

    return constructDto(label, fetchOptions);
  }

  /**
   * <strong>Performance note</strong>: this method is upper bounded by the number of labels in the
   * space ({@link Space#MAX_LABELS}).
   */
  @Override
  @Transactional
  @MapPersistenceExceptions
  public void tombstoneLabel(@Nonnull LabelIdExt labelId) {
    final Label label =
        labelRepository
            .loadById(
                labelId,
                Loading.with(LabelLoadableField.PARENT)
                    .andWith(LabelLoadableField.SPACE)
                    .lockingWith(LockType.OPTIMISTIC)
                    .build())
            .orElseThrow(() -> LabelException.ofNotFound(labelId));
    final Set<Label> labelDescendants =
        labelRepository.loadAll(labelIsDescendantOf(label), Locking.with(LockType.OPTIMISTIC));

    labelDomainService.tombstoneLabel(label, labelDescendants, clock.instant());

    eventPublisher.publish(label.extractDomainEvents());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull LabelDto getLabel(@Nonnull LabelFetchQuery query) {
    final Label label = loadLabel(query.labelId(), query.fetchOptions());
    return constructDto(label, query.fetchOptions());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull CursoredPageDto<LabelDto> listLabels(@Nonnull LabelListQuery query) {
    final CursoredPage<LabelEntityDto> labels = labelQueryRepository.findAll(query);
    return labelMapper.toAppPageDto(labels, query.fieldsToInclude());
  }

  @Override
  @Transactional
  @MapPersistenceExceptions
  public @Nonnull LabelCapabilities<DomainCapability> getLabelDomainCapabilities(
      @Nonnull LabelIdExt labelId, @Nullable UserIdExt userId) {
    final Label label =
        labelRepository
            .loadById(labelId, Loading.with(LabelLoadableField.SPACE).build())
            .orElseThrow(() -> LabelException.ofNotFound(labelId));
    return doGetDomainCapabilities(label);
  }

  /**
   * Loads the label alongside its space and parent based on {@code fetchOptions}.
   *
   * @see #constructDto(Label, LabelFetchOptions)
   */
  private @Nonnull Label loadLabel(
      @Nonnull LabelIdExt labelId, @Nonnull LabelFetchOptions fetchOptions) {
    return loadLabel(labelId, fetchOptions, EntityLoadStrategy.ofDefault());
  }

  /**
   * Loads the label alongside its space and parent based on {@code fetchOptions}.
   *
   * <p><strong>Performance note</strong>: 1 query is performed.
   *
   * @see #constructDto(Label, LabelFetchOptions)
   */
  private @Nonnull Label loadLabel(
      @Nonnull LabelIdExt labelId,
      @Nonnull LabelFetchOptions fetchOptions,
      @Nonnull EntityLoadStrategy<LabelLoadableField> loadStrategy) {
    final var compositeLoadStrategy = EntityLoadStrategy.copyOf(loadStrategy);
    if (fetchOptions.fieldsToInclude().contains(LabelFetchOptionalField.SPACE_ID)
        || fetchOptions.fieldsToInclude().contains(LabelFetchOptionalField.CAPABILITIES)) {
      compositeLoadStrategy.andWith(LabelLoadableField.SPACE);
    }
    if (fetchOptions.fieldsToInclude().contains(LabelFetchOptionalField.PARENT_ID)) {
      compositeLoadStrategy.andWith(LabelLoadableField.PARENT);
    }
    return labelRepository
        .loadById(labelId, compositeLoadStrategy.build())
        .orElseThrow(() -> LabelException.ofNotFound(labelId));
  }

  /**
   * Constructs a {@code LabelDto} from the provided {@code label} and {@code fetchOptions}.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <p>The label is expected to be loaded with:
   *
   * <ul>
   *   <li>its space if {@link LabelFetchOptionalField#SPACE_ID SPACE_ID} or {@link
   *       LabelFetchOptionalField#CAPABILITIES CAPABILITIES} is requested in {@code fetchOptions}
   *   <li>its parent if {@link LabelFetchOptionalField#PARENT_ID PARENT_ID} is requested in {@code
   *       fetchOptions}
   * </ul>
   *
   * <p>0-3 queries are performed. In particular:
   *
   * <ul>
   *   <li>1 additional query is performed if {@link LabelFetchOptionalField#ANCESTORS ANCESTORS} or
   *       {@link LabelFetchOptionalField#ANCESTOR_CHILDREN ANCESTOR_CHILDREN} are requested in
   *       {@code fetchOptions}
   *   <li>1 additional query is performed if {@link LabelFetchOptionalField#CHILDREN CHILDREN}, or
   *       {@link LabelFetchOptionalField#ANCESTOR_CHILDREN ANCESTOR_CHILDREN} and {@link
   *       LabelFetchOptionalField#ANCESTORS ANCESTORS} are requested in {@code fetchOptions}
   *   <li>1 additional query is performed if {@link LabelFetchOptionalField#CAPABILITIES
   *       CAPABILITIES} is requested in {@code fetchOptions}
   * </ul>
   *
   * @see #loadLabel(LabelIdExt, LabelFetchOptions)
   */
  private @Nonnull LabelDto constructDto(
      @Nonnull Label label, @Nonnull LabelFetchOptions fetchOptions) {
    // optionally fetch ancestors
    final CursoredPage<LabelEntityDto> labelAncestors =
        fetchOptions.fieldsToInclude().contains(LabelFetchOptionalField.ANCESTORS)
                || fetchOptions
                    .fieldsToInclude()
                    .contains(LabelFetchOptionalField.ANCESTOR_CHILDREN)
            ? labelQueryRepository.findAll(
                LabelListQuery.newBuilder(clock.instant())
                    .filterBy(labelIsAncestorOf(label))
                    .sortBy(fetchOptions.ancestorsSortRules())
                    .limit(fetchOptions.ancestorsLimit())
                    .build())
            : null;

    // optionally fetch children...
    final Set<Long> parentLabelDbIds = new HashSet<>();
    if (fetchOptions.fieldsToInclude().contains(LabelFetchOptionalField.CHILDREN)) {
      parentLabelDbIds.add(label.getIdNonNull());
    }
    // ... and ancestor children
    if (fetchOptions.fieldsToInclude().contains(LabelFetchOptionalField.ANCESTOR_CHILDREN)
        && labelAncestors != null) {
      parentLabelDbIds.addAll(labelAncestors.stream().map(LabelEntityDto::id).toList());
      // root labels
      parentLabelDbIds.add(null);
    }
    final Map<Long, CursoredPage<LabelEntityDto>> childrenMap =
        !parentLabelDbIds.isEmpty()
            ? labelQueryRepository.findAllChildrenGroupedByParent(
                labelDbIdIsIn(parentLabelDbIds),
                fetchOptions.childrenSortRules(),
                fetchOptions.childrenLimit())
            : null;

    // optionally calculate capabilities
    final LabelCapabilities<DomainCapability> domainCapabilities =
        fetchOptions.fieldsToInclude().contains(LabelFetchOptionalField.CAPABILITIES)
            ? doGetDomainCapabilities(label)
            : null;

    return labelMapper.toAppDto(
        label, labelAncestors, childrenMap, domainCapabilities, fetchOptions.fieldsToInclude());
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code label} is expected to be loaded with its {@code space}.
   *   <li>1 query is performed.
   * </ul>
   */
  private @Nonnull LabelCapabilities<DomainCapability> doGetDomainCapabilities(
      @Nonnull Label label) {
    label
        .getSpace()
        .setLoadedStats(
            spaceStatisticRepository.loadAll(
                spaceOfStatisticIs(label.getSpace())
                    .and(statisticTypeIs(SpaceStatisticType.LABELS))));
    return new LabelCapabilities<>(
        labelDomainService.canChangeName(label),
        labelDomainService.canChangeDescription(label),
        labelDomainService.canChangeColor(label),
        labelDomainService.canCreateLabel(label.getSpace(), label),
        labelDomainService.canTombstone(label));
  }
}
