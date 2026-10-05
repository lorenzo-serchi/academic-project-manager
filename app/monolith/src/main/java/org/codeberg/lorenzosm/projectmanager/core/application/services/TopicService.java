/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.capabilities.DomainCapability;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.command.TopicCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.command.TopicLabelAssignmentCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.command.TopicUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.query.TopicFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.query.TopicFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.in.query.TopicListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.out.TopicCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topic.out.TopicDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.Topic;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.TopicIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

public interface TopicService extends ApplicationService<Topic> {

  @Nonnull
  TopicDto createTopic(
      @Nonnull TopicCreationCommand creationCmd, @Nonnull TopicFetchOptions fetchOptions);

  @Nonnull
  TopicDto updateTopic(
      @Nonnull TopicUpdateCommand updateCmd, @Nonnull TopicFetchOptions fetchOptions);

  void addLabelToTopic(@Nonnull TopicLabelAssignmentCommand command);

  void removeLabelFromTopic(@Nonnull TopicLabelAssignmentCommand command);

  void tombstoneTopic(@Nonnull TopicIdExt topicId);

  @Nonnull
  CursoredPageDto<TopicDto> listTopics(@Nonnull TopicListQuery query);

  @Nonnull
  TopicDto getTopic(@Nonnull TopicFetchQuery query);

  @Nonnull
  TopicCapabilities<DomainCapability> getDomainCapabilities(
      @Nonnull TopicIdExt topicId, @Nonnull UserIdExt userId);
}
