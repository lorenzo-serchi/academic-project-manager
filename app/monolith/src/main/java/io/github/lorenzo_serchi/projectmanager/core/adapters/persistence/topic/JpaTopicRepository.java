/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.topic;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIsNotTombstoned;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification.topicDbIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification.messageHasNoParent;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.Join;
import jakarta.transaction.TransactionScoped;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.UnhandledOptionalFieldException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.OptionalFieldsJob;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.label.JpaLabelRepository;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.topicmessage.JpaTopicMessageRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.TopicQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.LabelEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TopicEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TopicMessageEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic.TopicLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicLabelAssignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicLabelAssignment.TopicLabelAssignmentId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicLabelAssignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic_;

@TransactionScoped
public class JpaTopicRepository extends JpaAbstractRepository<Topic, TopicIdExt, TopicLoadableField>
    implements TopicRepository, TopicQueryRepository {

  private final JpaLabelRepository jpaLabelRepository;
  private final JpaTopicMessageRepository jpaTopicMessageRepository;
  private final JpaTopicSpecificationMapper specificationMapper;
  private final JpaTopicSortRuleMapper sortRuleMapper;
  private final JpaTopicProjectionBundle defaultProjectionBundle;

  @Inject
  public JpaTopicRepository(
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaTopicSpecificationMapper specificationMapper,
      @Nonnull JpaTopicSortRuleMapper sortRuleMapper,
      @Nonnull JpaTopicProjectionBundle defaultProjectionBundle,
      @Nonnull JpaLabelRepository jpaLabelRepository,
      @Nonnull JpaTopicMessageRepository jpaTopicMessageRepository) {
    super(
        Topic.class,
        TopicSpecification::topicIdIs,
        TopicSpecification::topicIsTombstoned,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
    this.jpaLabelRepository = jpaLabelRepository;
    this.jpaTopicMessageRepository = jpaTopicMessageRepository;
  }

  @Override
  public @Nonnull CursoredPage<TopicEntityDto> findAll(@Nonnull TopicListQuery query) {
    final var optionalFieldsJob = OptionalFieldsJob.from(query).build();

    // fetch topics with a partial projection
    final CursoredPage<TopicEntityDtoPartial> partialTopicsPage =
        jpaUtils.findAll(
            query,
            specificationMapper,
            sortRuleMapper,
            defaultProjectionBundle,
            optionalFieldsJob,
            Topic.class);

    // fetch missing data
    final Set<Long> topicDbIds = partialTopicsPage.getFieldSet(TopicEntityDtoPartial::id);
    Map<Long, CursoredPage<LabelEntityDto>> labelsMap = null;
    Map<Long, CursoredPage<TopicMessageEntityDto>> rootMessagesMap = null;
    for (TopicListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
      switch (fieldToInclude) {
        case LABELS ->
            labelsMap =
                jpaLabelRepository.findAllGroupedByEntity(
                    Topic.class,
                    topicDbIds,
                    (topic, ctx) -> {
                      final Join<Topic, TopicLabelAssignment> labelAssignments =
                          ctx.join(topic, Topic_.labelAssignments);
                      return ctx.join(labelAssignments, TopicLabelAssignment_.label);
                    },
                    labelIsNotTombstoned(),
                    query.labelsSortRules(),
                    query.labelsLimit());
        case ROOT_MESSAGES ->
            rootMessagesMap =
                jpaTopicMessageRepository.findMessagesGroupedByTopicMatching(
                    topicDbIdIsIn(topicDbIds),
                    messageHasNoParent(),
                    query.rootMessagesSortRules(),
                    query.rootMessagesLimit());
        default -> throw new UnhandledOptionalFieldException(fieldToInclude);
      }
    }

    // build the complete page
    return toCompletePage(partialTopicsPage, labelsMap, rootMessagesMap);
  }

  @Override
  protected final @Nonnull EntityGraph<Topic> toEntityGraph(
      @Nonnull Set<TopicLoadableField> fieldsToLoad) {
    final EntityGraph<Topic> graph = em.createEntityGraph(Topic.class);
    for (TopicLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case ASSIGNMENT -> graph.addAttributeNode(Topic_.assignment);
            case CREATOR -> graph.addAttributeNode(Topic_.creator);
            case CREATOR_USER ->
                graph.addSubgraph(Topic_.creator).addAttributeNode(SpaceMember_.user);
            case ASSIGNMENT_SPACE ->
                graph.addSubgraph(Topic_.assignment).addAttributeNode(Assignment_.space);
            case LABELS ->
                graph
                    .addElementSubgraph(Topic_.labelAssignments)
                    .addAttributeNode(TopicLabelAssignment_.label);
          };
    }
    return graph;
  }

  private @Nonnull CursoredPage<TopicEntityDto> toCompletePage(
      @Nonnull CursoredPage<TopicEntityDtoPartial> partialTopicsPage,
      @Nullable Map<Long, CursoredPage<LabelEntityDto>> labelsMap,
      @Nullable Map<Long, CursoredPage<TopicMessageEntityDto>> rootMessagesMap) {
    return CursoredPage.mappingFrom(
        partialTopicsPage,
        partialTopic ->
            partialTopic
                .toCompleteDtoBuilder()
                .creator(
                    partialTopic.creator() != null
                        ? partialTopic
                            .creator()
                            .toCompleteDtoBuilder()
                            .user(
                                Objects.requireNonNull(partialTopic.creator().user())
                                    .toSummaryDto())
                            .build()
                        : null)
                .labels(labelsMap != null ? labelsMap.get(partialTopic.id()) : null)
                .rootMessages(
                    rootMessagesMap != null ? rootMessagesMap.get(partialTopic.id()) : null)
                .build());
  }

  @Override
  public void addTopicLabelAssignment(
      @Nonnull TopicLabelAssignment topicLabelAssignment, int labelsLimit) {
    em.persist(topicLabelAssignment);
    final int affectedCount =
        em.createQuery(
                """
                UPDATE Topic t
                SET t.labelsCount = t.labelsCount + 1
                WHERE t.labelsCount + 1 <= :labelsLimit
                """)
            .setParameter("labelsLimit", labelsLimit)
            .executeUpdate();
    if (affectedCount == 0) {
      throw TopicException.ofLabelsLimitReached(labelsLimit);
    }
  }

  @Override
  public void removeTopicLabelAssignment(@Nonnull Topic topic, @Nonnull Label label) {
    final int affectedCount =
        em.createQuery("DELETE FROM TopicLabelAssignment a WHERE a.id = :topicLabelAssignmentId")
            .setParameter(
                "topicLabelAssignmentId",
                new TopicLabelAssignmentId(topic.getIdNonNull(), label.getIdNonNull()))
            .executeUpdate();
    if (affectedCount > 0) {
      em.createQuery("UPDATE Topic t SET t.labelsCount = t.labelsCount - 1").executeUpdate();
    }
  }

  @Override
  public void increaseTopicMessagesCount(@Nonnull Topic topic, int messagesLimit) {
    final int affectedCount =
        em.createQuery(
                """
                UPDATE Topic t
                SET t.messagesCount = t.messagesCount + 1
                WHERE t.messagesCount + 1 <= :messagesLimit
                """)
            .setParameter("messagesLimit", messagesLimit)
            .executeUpdate();
    if (affectedCount == 0) {
      throw TopicException.ofMessagesLimitReached(messagesLimit);
    }
  }

  @Override
  public void decreaseTopicMessagesCount(@Nonnull Topic topic) {
    em.createQuery("UPDATE Topic t SET t.messagesCount = t.messagesCount - 1").executeUpdate();
  }
}
