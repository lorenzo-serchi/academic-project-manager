/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.command.TopicCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.command.TopicLabelAssignmentCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.command.TopicUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.in.query.TopicListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out.TopicCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topic.out.TopicDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.Topic;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topic.TopicIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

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
