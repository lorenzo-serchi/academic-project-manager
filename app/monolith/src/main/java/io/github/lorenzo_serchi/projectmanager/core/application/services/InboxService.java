/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxEntryCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxEntryFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxEntryListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.out.InboxDto;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.in.InboxEntryUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inboxentry.out.InboxEntryDto;

public interface InboxService {

  @Nonnull
  InboxDto updateInbox(
      @Nonnull InboxUpdateCommand updateCmd, @Nonnull InboxFetchOptions fetchOptions);

  @Nonnull
  InboxDto getInbox(@Nonnull InboxFetchQuery query);

  void createInboxEntries(@Nonnull InboxEntryCreationCommand command);

  @Nonnull
  InboxEntryDto updateInboxEntry(@Nonnull InboxEntryUpdateCommand command);

  @Nonnull
  InboxEntryDto getInboxEntry(@Nonnull InboxEntryFetchQuery getQuery);

  @Nonnull
  CursoredPageDto<InboxEntryDto> listInboxEntries(@Nonnull InboxEntryListQuery query);
}
