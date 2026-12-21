/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.seeders;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.TopicGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.TopicModel;

@ApplicationScoped
@Transactional
public class TopicSeeder {

  private final TransactionUtils txUtils;
  private final AssignmentRepository assignmentRepository;
  private final TopicGenerator topicGenerator;
  private final AssignmentSeeder assignmentSeeder;

  @Inject
  public TopicSeeder(
      @Nonnull TransactionUtils txUtils,
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull TopicGenerator topicGenerator,
      @Nonnull AssignmentSeeder assignmentSeeder) {
    this.txUtils = txUtils;
    this.assignmentRepository = assignmentRepository;
    this.topicGenerator = topicGenerator;
    this.assignmentSeeder = assignmentSeeder;
  }

  public @Nonnull Topic createTopic(
      @Nonnull Assignment assignment, @Nonnull Set<Label> availableLabels) {
    return topicGenerator.generateTopic(
        assignment, getAssignmentParticipants(assignment), availableLabels, TopicModel.ofDefault());
  }

  public @Nonnull Topic createTopic(@Nonnull Assignment assignment) {
    return topicGenerator.generateTopic(
        assignment, getAssignmentParticipants(assignment), emptySet(), TopicModel.ofDefault());
  }

  public @Nonnull Topic createTopic(@Nonnull Assignment assignment, @Nonnull SpaceMember creator) {
    return topicGenerator.generateTopic(
        assignment, Set.of(creator), emptySet(), TopicModel.ofDefault());
  }

  public @Nonnull Set<Topic> createTopics(@Nonnull Assignment assignment, int count) {
    return topicGenerator.generateTopics(
        assignment,
        getAssignmentParticipants(assignment),
        emptySet(),
        TopicModel.ofDefault(),
        count);
  }

  private @Nonnull Set<SpaceMember> getAssignmentParticipants(@Nonnull Assignment assignment) {
    return txUtils.runInNewTransaction(() ->
        assignmentRepository
            .loadById(assignment.getAssignmentId())
            .map(Assignment::getParticipants)
            .orElseThrow());
  }
}
