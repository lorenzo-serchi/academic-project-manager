/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.resourcecomment;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.resourcecomment.in.query.ResourceCommentListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.ResourceCommentQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.ResourceCommentEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment.ResourceCommentLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceCommentSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment.ResourceComment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember_;

@TransactionScoped
public class JpaResourceCommentRepository
    extends JpaAbstractRepository<
        ResourceComment, ResourceCommentIdExt, ResourceCommentLoadableField>
    implements ResourceCommentRepository, ResourceCommentQueryRepository {

  private final JpaResourceCommentSpecificationMapper specificationMapper;
  private final JpaResourceCommentSortRuleMapper sortRuleMapper;
  private final JpaResourceCommentProjectionBundle defaultProjectionBundle;

  @Inject
  public JpaResourceCommentRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaResourceCommentSpecificationMapper specificationMapper,
      @Nonnull JpaResourceCommentSortRuleMapper sortRuleMapper,
      @Nonnull JpaResourceCommentProjectionBundle defaultProjectionBundle) {
    super(
        ResourceComment.class,
        ResourceCommentSpecification::commentIdIs,
        ResourceCommentSpecification::commentIsTombstoned,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
  }

  @Override
  public @Nonnull CursoredPage<ResourceCommentEntityDto> findAll(
      @Nonnull ResourceCommentListQuery query) {
    return CursoredPage.mappingFrom(
        jpaUtils.findAll(
            query,
            specificationMapper,
            sortRuleMapper,
            defaultProjectionBundle,
            OptionalFieldsJob.from(query).build(),
            ResourceComment.class),
        partialComment ->
            partialComment.toSummaryDto(
                partialSpaceMember ->
                    partialSpaceMember
                        .toCompleteDtoBuilder()
                        .user(Objects.requireNonNull(partialSpaceMember.user()).toSummaryDto())
                        .build()));
  }

  @Override
  protected @Nonnull EntityGraph<ResourceComment> toEntityGraph(
      @Nonnull Set<ResourceCommentLoadableField> fieldsToLoad) {
    final EntityGraph<ResourceComment> graph = em.createEntityGraph(ResourceComment.class);
    for (ResourceCommentLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case RESOURCE -> graph.addAttributeNode(ResourceComment_.resource);
            case RESOURCE_ASSIGNMENT ->
                graph.addSubgraph(ResourceComment_.resource).addAttributeNode(Resource_.assignment);
            case CREATOR -> graph.addAttributeNode(ResourceComment_.creator);
            case CREATOR_USER ->
                graph.addSubgraph(ResourceComment_.creator).addAttributeNode(SpaceMember_.user);
          };
    }
    return graph;
  }
}
