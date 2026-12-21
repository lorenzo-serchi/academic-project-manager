/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.generators;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.datafaker.Faker;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.command.TopicCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.events.TopicEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.services.TopicDomainService;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TopicModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.TimeRange;

@ApplicationScoped
public class TopicGenerator {

  // parameters
  private static final Duration TOPIC_CREATION_DURATION = Duration.of(365, ChronoUnit.DAYS);

  // distributions
  private static final Function<Set<Label>, Set<Label>> ASSIGNED_LABELS =
      availableLabels -> {
        final Faker faker = GenerationContext.ofDefault().faker();
        Set<Label> randomSet =
            availableLabels.stream()
                .filter(label -> faker.random().nextBoolean())
                .collect(Collectors.toSet());
        if (randomSet.isEmpty() && !availableLabels.isEmpty()) {
          randomSet =
              Set.of(
                  faker
                      .options()
                      .option(
                          availableLabels.stream()
                              .sorted(Comparator.comparing(Label::getIdNonNull))
                              .toArray(Label[]::new)));
        }
        return randomSet;
      };
  private static final Function<Set<SpaceMember>, SpaceMember> CREATOR =
      availableCreators ->
          GenerationContext.ofDefault()
              .faker()
              .options()
              .option(
                  availableCreators.stream()
                      .sorted(Comparator.comparing(SpaceMember::getIdNonNull))
                      .toArray(SpaceMember[]::new));

  private final TopicDomainService topicDomainService;
  private final TopicEventPublisher topicEventPublisher;

  @Inject
  public TopicGenerator(
      @Nonnull TopicDomainService topicDomainService,
      @Nonnull TopicEventPublisher topicEventPublisher) {
    this.topicDomainService = topicDomainService;
    this.topicEventPublisher = topicEventPublisher;
  }

  public @Nonnull TopicCreationCommand.Builder generateTopicCreationCommand(
      @Nonnull Assignment assignment,
      @Nonnull Set<SpaceMember> availableCreators,
      @Nonnull Set<Label> availableLabels,
      @Nonnull TopicModel topicModel) {
    final ModelGenerator<TopicModel> topicModelGenerator = ModelGenerator.fromModel(topicModel);
    return TopicCreationCommand.newBuilder()
        .assignmentId(assignment.getAssignmentId())
        .title(topicModelGenerator.generateField(TopicModel::title))
        .body(topicModelGenerator.generateField(TopicModel::body))
        .creatorUserId(CREATOR.apply(availableCreators).getUserId())
        .urgency(topicModelGenerator.generateField(TopicModel::urgency))
        .labelIds(
            ASSIGNED_LABELS.apply(availableLabels).stream()
                .map(Label::getLabelId)
                .collect(Collectors.toSet()));
  }

  public @Nonnull Topic generateTopic(
      @Nonnull Assignment assignment,
      @Nonnull Set<SpaceMember> availableCreators,
      @Nonnull Set<Label> availableLabels,
      @Nonnull TopicModel topicModel) {
    return doGenerateTopic(
        assignment,
        availableCreators,
        availableLabels,
        topicModel,
        InstantUtils.randomBetween(
            TimeRange.of(assignment.getCreatedAt(), TOPIC_CREATION_DURATION)));
  }

  public @Nonnull Set<Topic> generateTopics(
      @Nonnull Assignment assignment,
      @Nonnull Set<SpaceMember> availableCreators,
      @Nonnull Set<Label> availableLabels,
      @Nonnull TopicModel topicModel,
      int count) {
    final Set<Topic> topics = new HashSet<>();
    for (int i = 0; i < count; i++) {
      topics.add(
          doGenerateTopic(
              assignment,
              availableCreators,
              availableLabels,
              topicModel,
              InstantUtils.randomBetween(
                  TimeRange.of(assignment.getCreatedAt(), TOPIC_CREATION_DURATION))));
    }
    return topics;
  }

  private @Nonnull Topic doGenerateTopic(
      @Nonnull Assignment assignment,
      @Nonnull Set<SpaceMember> availableCreators,
      @Nonnull Set<Label> availableLabels,
      @Nonnull TopicModel topicModel,
      @Nonnull Instant createdAt) {
    final ModelGenerator<TopicModel> topicModelGenerator = ModelGenerator.fromModel(topicModel);
    final Topic topic =
        topicDomainService.createTopic(
            assignment,
            topicModelGenerator.generateField(TopicModel::title),
            topicModelGenerator.generateField(TopicModel::body),
            CREATOR.apply(availableCreators),
            topicModelGenerator.generateField(TopicModel::urgency),
            ASSIGNED_LABELS.apply(availableLabels),
            createdAt);
    topicEventPublisher.publish(topic.extractDomainEvents());
    return topic;
  }
}
