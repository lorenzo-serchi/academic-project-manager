/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.ApplicationService;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.command.TopicMessageCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.command.TopicMessageUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.in.query.TopicMessageListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.topicmessage.out.TopicMessageDto;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessage;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageIdExt;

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
