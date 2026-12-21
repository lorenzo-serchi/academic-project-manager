/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.label;

import static java.util.Collections.emptyMap;
import static java.util.stream.Collectors.toMap;
import static io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage.emptyPage;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelDbIdIsIn;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.TransactionScoped;
import java.time.Clock;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.UnhandledOptionalFieldException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.query.JpaQuery;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaContext;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination.CursorDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.AbstractTreeNode_;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.query.LabelQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label.LabelLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label_;

@TransactionScoped
public class JpaLabelRepository extends JpaAbstractRepository<Label, LabelIdExt, LabelLoadableField>
    implements LabelRepository, LabelQueryRepository {

  private static final String ENTITY_ROOT_ALIAS = "entity";
  private static final String ENTITY_DB_ID_ALIAS = "entity_id";
  private static final String LABEL_ALIAS = "entity_label";
  private final Clock clock;
  private final JpaLabelSpecificationMapper specificationMapper;
  private final JpaLabelSortRuleMapper sortRuleMapper;
  private final JpaLabelProjectionBundle defaultProjectionBundle;

  @Inject
  public JpaLabelRepository(
      @Nonnull Clock clock,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaLabelSpecificationMapper specificationMapper,
      @Nonnull JpaLabelSortRuleMapper sortRuleMapper,
      @Nonnull JpaLabelProjectionBundle defaultProjectionBundle) {
    super(
        Label.class,
        LabelSpecification::labelIdIs,
        LabelSpecification::labelIsTombstoned,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.clock = clock;
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
  }

  // FIXME [deletion] exclude tombstoned
  @Override
  public @Nonnull CursoredPage<LabelEntityDto> findAll(@Nonnull LabelListQuery query) {
    final OptionalFieldsJob<LabelListOptionalField> optionalFieldsJob =
        OptionalFieldsJob.from(query)
            .setPrecedence(LabelListOptionalField.ANCESTORS, LabelListOptionalField.CHILDREN)
            .build();

    // fetch the page of labels with a partial projection
    final CursoredPage<LabelEntityDtoPartial> partialLabelsPage =
        jpaUtils.findAll(
            query,
            specificationMapper,
            sortRuleMapper,
            defaultProjectionBundle,
            optionalFieldsJob,
            Label.class);

    // fetch missing data
    final Set<Long> labelIds = partialLabelsPage.getFieldSet(LabelEntityDtoPartial::id);
    Map<Long, CursoredPage<LabelEntityDtoPartial>> ancestorsMap = null;
    Map<Long, CursoredPage<LabelEntityDtoPartial>> childrenMap = null;
    for (LabelListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
      switch (fieldToInclude) {
        case ANCESTORS ->
            // TODO [performance] no need to fetch an ancestor if it is already in partialLabelsPage
            ancestorsMap =
                doFindAllAncestorsGroupedByDescendantMatching(
                    labelDbIdIsIn(labelIds), query.ancestorsSortRules(), query.ancestorsLimit());
        case CHILDREN -> {
          // labels in current page
          final Set<Long> parentResourceIds = new HashSet<>(labelIds);
          // ancestors
          if (optionalFieldsJob.isMissing(LabelListOptionalField.ANCESTOR_CHILDREN)) {
            parentResourceIds.addAll(
                Objects.requireNonNull(ancestorsMap).values().stream()
                    .flatMap(CursoredPage::stream)
                    .map(LabelEntityDtoPartial::id)
                    .toList());
            // root labels
            parentResourceIds.add(null);
          }
          childrenMap =
              !parentResourceIds.isEmpty()
                  ? doFindAllChildrenGroupedByParentMatching(
                      labelDbIdIsIn(parentResourceIds),
                      query.childrenSortRules(),
                      query.childrenLimit())
                  : emptyMap();
        }
        case ANCESTOR_CHILDREN -> {
          // handled by CHILDREN case
        }
        default -> throw new UnhandledOptionalFieldException(fieldToInclude);
      }
    }

    // build complete page
    return toCompletePage(partialLabelsPage, childrenMap, ancestorsMap);
  }

  @Override
  protected final @Nonnull EntityGraph<Label> toEntityGraph(
      @Nonnull Set<LabelLoadableField> fieldsToLoad) {
    final EntityGraph<Label> graph = em.createEntityGraph(Label.class);
    for (LabelLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case SPACE -> graph.addAttributeNode(Label_.space);
            case PARENT -> graph.addAttributeNode(Label_.parentLabel);
          };
    }
    return graph;
  }

  private @Nonnull CursoredPage<LabelEntityDto> toCompletePage(
      @Nullable CursoredPage<LabelEntityDtoPartial> partialLabelsPage,
      @Nullable Map<Long, CursoredPage<LabelEntityDtoPartial>> allChildren,
      @Nullable Map<Long, CursoredPage<LabelEntityDtoPartial>> allAncestors) {
    if (partialLabelsPage == null) {
      return emptyPage();
    }
    return CursoredPage.mappingFrom(
        partialLabelsPage,
        partialLabel ->
            partialLabel
                .toCompleteDtoBuilder()
                .children(
                    allChildren != null
                        ? toCompletePage(allChildren.get(partialLabel.id()), null, null)
                        : null)
                .ancestors(
                    allAncestors != null
                        ? toCompletePage(allAncestors.get(partialLabel.id()), allChildren, null)
                        : null)
                .spaceId(partialLabel.spaceId())
                .build());
  }

  @Override
  public @Nonnull Map<Long, CursoredPage<LabelEntityDto>> findAllChildrenGroupedByParent(
      @Nonnull Specification<Label> parentSpecification,
      @Nonnull List<LabelSortRule> childrenSortRules,
      int limitPerPage) {
    return doFindAllChildrenGroupedByParentMatching(
            parentSpecification, childrenSortRules, limitPerPage)
        .entrySet()
        .stream()
        .collect(
            toMap(
                Entry::getKey,
                e -> CursoredPage.mappingFrom(e.getValue(), LabelEntityDtoPartial::toSummaryDto)));
  }

  // FIXME [deletion] exclude tombstoned
  public @Nonnull <E extends AbstractBaseEntity>
      Map<Long, CursoredPage<LabelEntityDto>> findAllGroupedByEntity(
          @Nonnull Class<E> entityType,
          @Nonnull Set<Long> entityDbIds,
          @Nonnull BiFunction<From<?, E>, JpaContext, Join<?, Label>> labelLocator,
          @Nonnull Specification<Label> labelSpecification,
          @Nonnull List<LabelSortRule> sortRules,
          int limitPerPage) {
    return JpaQuery.from(Label.class, em)
        .project(
            (label, ctx) -> {
              final Root<E> entity = ctx.fromNew(entityType, ENTITY_ROOT_ALIAS);
              return JpaBasicProjection.newBuilder()
                  .addSelection(entity.get(AbstractBaseEntity_.id).alias(ENTITY_DB_ID_ALIAS))
                  .addProjection(
                      defaultProjectionBundle.projectNonOptionalFields(label, ctx),
                      defaultProjectionBundle.getProjectionType(),
                      LABEL_ALIAS)
                  .build();
            })
        .filteringBy(
            (label, cb, ctx) -> {
              final Root<E> entity = ctx.fromExisting(entityType, ENTITY_ROOT_ALIAS);
              final Predicate joinPredicate =
                  label
                      .get(AbstractBaseEntity_.id)
                      .in(labelLocator.apply(entity, ctx).get(AbstractBaseEntity_.id));
              return cb.and(
                  joinPredicate,
                  entity.get(AbstractBaseEntity_.id).in(entityDbIds),
                  specificationMapper.toCriteriaPredicate(labelSpecification, label, cb, ctx));
            })
        .sortingBy(
            (label, ctx) ->
                sortRuleMapper.toJpaSortRules(
                    new LabelCursor(clock.instant()), CursorDirection.NEXT, sortRules, label, ctx))
        .getCursoredPagesGroupedBy(
            (proj, tuple) -> proj.get(ENTITY_DB_ID_ALIAS, Long.class, tuple),
            (proj, tuple) ->
                defaultProjectionBundle.extractEntityDto(
                    proj.get(LABEL_ALIAS, defaultProjectionBundle.getProjectionType()), tuple),
            (proj, jpaSortRules, tuple) ->
                defaultProjectionBundle.extractCursor(
                    proj.get(LABEL_ALIAS, defaultProjectionBundle.getProjectionType()),
                    jpaSortRules,
                    tuple),
            limitPerPage)
        .entrySet()
        .stream()
        .collect(
            toMap(
                Entry::getKey,
                e -> CursoredPage.mappingFrom(e.getValue(), LabelEntityDtoPartial::toSummaryDto)));
  }

  // FIXME [deletion] exclude tombstoned
  private @Nonnull Map<Long, CursoredPage<LabelEntityDtoPartial>>
      doFindAllAncestorsGroupedByDescendantMatching(
          @Nonnull Specification<Label> descendantSpecification,
          @Nonnull List<LabelSortRule> ancestorsSortRules,
          long limitPerPage) {
    return jpaUtils.findAllGroupedBy(
        (descendant, ancestor, ctx) ->
            jpaUtils.isDescendantOf(
                descendant.get(AbstractTreeNode_.fullPath), ancestor.get(AbstractTreeNode_.fullPath)),
        descendantSpecification,
        null,
        specificationMapper,
        ancestorsSortRules,
        sortRuleMapper,
        defaultProjectionBundle,
        () -> new LabelCursor(clock.instant()),
        limitPerPage,
        Label.class);
  }

  private @Nonnull Map<Long, CursoredPage<LabelEntityDtoPartial>>
      doFindAllChildrenGroupedByParentMatching(
          @Nonnull Specification<Label> parentSpecification,
          @Nonnull List<LabelSortRule> childrenSortRules,
          long limitPerPage) {
    // FIXME [deletion] exclude tombstoned
    return jpaUtils.findAllGroupedBy(
        (parent, child, ctx) ->
            child
                .get(Label_.parentLabel)
                .get(AbstractBaseEntity_.id)
                .equalTo(parent.get(AbstractBaseEntity_.id)),
        parentSpecification,
        null,
        specificationMapper,
        childrenSortRules,
        sortRuleMapper,
        defaultProjectionBundle,
        () -> new LabelCursor(clock.instant()),
        limitPerPage,
        Label.class);
  }
}
