/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.command.TopicMessageCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.command.TopicMessageUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.topicmessage.out.TopicMessageDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;

public interface TopicMessageService extends ApplicationService<TopicMessage> {

  @Nonnull
  TopicMessageDto createMessage(
      @Nonnull TopicMessageCreationCommand creationCmd,
      @Nonnull TopicMessageFetchOptions fetchOptions);

  @Nonnull
  TopicMessageDto updateMessage(
      @Nonnull TopicMessageUpdateCommand updateCmd, @Nonnull TopicMessageFetchOptions fetchOptions);

  void tombstoneMessage(@Nonnull TopicMessageIdExt messageId);

  @Nonnull
  CursoredPageDto<TopicMessageDto> listMessages(@Nonnull TopicMessageListQuery query);

  @Nonnull
  TopicMessageDto getMessage(@Nonnull TopicMessageFetchQuery query);
}
