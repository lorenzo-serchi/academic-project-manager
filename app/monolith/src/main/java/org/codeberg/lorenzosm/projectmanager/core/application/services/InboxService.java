/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.services;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.inbox.in.InboxEntryCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.inbox.in.InboxEntryFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.inbox.in.InboxEntryListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.inbox.in.InboxFetchOptions;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.inbox.in.InboxFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.inbox.in.InboxUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.inbox.out.InboxDto;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.inboxentry.in.InboxEntryUpdateCommand;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.inboxentry.out.InboxEntryDto;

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
