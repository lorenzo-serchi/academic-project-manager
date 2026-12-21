/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.topicmessage;

import static java.util.stream.Collectors.toMap;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityGraph;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaAbstractRepository;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.JpaRepositoryConfig;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.query.JpaQuery;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.CursorPagination.CursorDirection;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CursoredPage;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.topic.JpaTopicSpecificationMapper;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageSortRule;
import io.github.lorenzo_serchi.projectmanager.core.application.query.TopicMessageQueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.TopicMessageEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage.TopicMessageLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageSpecification;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage_;

@TransactionScoped
public class JpaTopicMessageRepository
    extends JpaAbstractRepository<TopicMessage, TopicMessageIdExt, TopicMessageLoadableField>
    implements TopicMessageRepository, TopicMessageQueryRepository {

  private static final String TOPIC_DB_ID_ALIAS = "topic_id";
  private static final String TOPIC_MESSAGE_ALIAS = "topic_topicMessage";
  private final Clock clock;
  private final JpaTopicMessageSpecificationMapper specificationMapper;
  private final JpaTopicMessageSortRuleMapper sortRuleMapper;
  private final JpaTopicMessageProjectionBundle defaultProjectionBundle;
  private final JpaTopicSpecificationMapper topicSpecificationMapper;

  @Inject
  public JpaTopicMessageRepository(
      @Nonnull Clock clock,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig config,
      @Nonnull JpaUtils jpaUtils,
      @Nonnull JpaTopicMessageSpecificationMapper specificationMapper,
      @Nonnull JpaTopicMessageSortRuleMapper sortRuleMapper,
      @Nonnull JpaTopicMessageProjectionBundle defaultProjectionBundle,
      @Nonnull JpaTopicSpecificationMapper topicSpecificationMapper) {
    super(
        TopicMessage.class,
        TopicMessageSpecification::messageIdIs,
        TopicMessageSpecification::messageIsTombstoned,
        specificationMapper,
        jpaUtils,
        config,
        em);
    this.clock = clock;
    this.specificationMapper = specificationMapper;
    this.sortRuleMapper = sortRuleMapper;
    this.defaultProjectionBundle = defaultProjectionBundle;
    this.topicSpecificationMapper = topicSpecificationMapper;
  }

  @Override
  public @Nonnull CursoredPage<TopicMessageEntityDto> findAll(
      @Nonnull TopicMessageListQuery query) {
    return CursoredPage.mappingFrom(
        jpaUtils.findAll(
            query,
            specificationMapper,
            sortRuleMapper,
            defaultProjectionBundle,
            TopicMessage.class),
        partialMessage ->
            partialMessage
                .toCompleteDtoBuilder(
                    partialSpaceMember ->
                        partialSpaceMember
                            .toCompleteDtoBuilder()
                            .user(Objects.requireNonNull(partialSpaceMember.user()).toSummaryDto())
                            .build())
                .build());
  }

  @Override
  protected @Nonnull EntityGraph<TopicMessage> toEntityGraph(
      @Nonnull Set<TopicMessageLoadableField> fieldsToLoad) {
    final EntityGraph<TopicMessage> graph = em.createEntityGraph(TopicMessage.class);
    for (TopicMessageLoadableField fieldToLoad : fieldsToLoad) {
      // exhaustive switching
      @SuppressWarnings("unused")
      final var ignored =
          switch (fieldToLoad) {
            case CREATOR -> graph.addAttributeNode(TopicMessage_.creator);
            case CREATOR_USER ->
                graph.addSubgraph(TopicMessage_.creator).addAttributeNode(SpaceMember_.user);
            case PARENT -> graph.addAttributeNode(TopicMessage_.parentMessage);
            case TOPIC -> graph.addAttributeNode(TopicMessage_.topic);
            case TOPIC_ASSIGNMENT ->
                graph.addSubgraph(TopicMessage_.topic).addAttributeNode(Topic_.assignment);
            case TOPIC_ASSIGNMENT_SPACE ->
                graph
                    .addSubgraph(TopicMessage_.topic)
                    .addSubgraph(Topic_.assignment)
                    .addAttributeNode(Assignment_.space);
          };
    }
    return graph;
  }

  public @Nonnull Map<Long, CursoredPage<TopicMessageEntityDto>> findMessagesGroupedByTopicMatching(
      @Nonnull Specification<Topic> topicSpecification,
      @Nonnull Specification<TopicMessage> messageSpecification,
      @Nonnull List<TopicMessageSortRule> messagesSortRules,
      int limitPerPage) {
    return JpaQuery.from(TopicMessage.class, em)
        .project(
            (message, ctx) ->
                JpaBasicProjection.newBuilder()
                    .addSelection(message.get(TopicMessage_.topic).alias(TOPIC_DB_ID_ALIAS))
                    .addProjection(
                        defaultProjectionBundle.projectNonOptionalFields(message, ctx),
                        defaultProjectionBundle.getProjectionType(),
                        TOPIC_MESSAGE_ALIAS)
                    .build())
        .filteringBy(
            (topicMessage, cb, ctx) ->
                cb.and(
                    topicSpecificationMapper.toCriteriaPredicate(
                        topicSpecification, ctx.join(topicMessage, TopicMessage_.topic), cb, ctx),
                    specificationMapper.toCriteriaPredicate(
                        messageSpecification, topicMessage, cb, ctx)))
        .sortingBy(
            (teamMember, ctx) ->
                sortRuleMapper.toJpaSortRules(
                    new TopicMessageCursor(clock.instant()),
                    CursorDirection.NEXT,
                    messagesSortRules,
                    teamMember,
                    ctx))
        .getCursoredPagesGroupedBy(
            (proj, tuple) -> proj.get(TOPIC_DB_ID_ALIAS, Long.class, tuple),
            defaultProjectionBundle.getEntityDtoExtractor(),
            defaultProjectionBundle.getCursorExtractor(),
            limitPerPage)
        .entrySet()
        .stream()
        .collect(
            toMap(
                Entry::getKey,
                e ->
                    CursoredPage.mappingFrom(
                        e.getValue(),
                        partialTopicMessage ->
                            partialTopicMessage.toSummaryDto(
                                partialSpaceMember ->
                                    partialSpaceMember
                                        .toCompleteDtoBuilder()
                                        .user(
                                            Objects.requireNonNull(partialSpaceMember.user())
                                                .toSummaryDto())
                                        .build()))));
  }
}
