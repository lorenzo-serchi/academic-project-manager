/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.inbox;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.core.application.dto.inbox.in.CreateUpdateCommand;
import org.codeberg.lorenzosm.core.application.dto.inbox.in.GetUpdateQuery;
import org.codeberg.lorenzosm.core.application.dto.inbox.out.InboxDto;
import org.codeberg.lorenzosm.core.application.dto.update.in.ChangeUpdateCommand;
import org.codeberg.lorenzosm.core.application.dto.update.in.UpdateCursor;
import org.codeberg.lorenzosm.core.application.dto.update.out.UpdateDto;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public interface InboxService {

  void addUpdate(@Nonnull CreateUpdateCommand command);

  @Nonnull
  InboxDto getInbox(@Nonnull UserId userId);

  @Nonnull
  UpdateDto getUpdate(@Nonnull GetUpdateQuery getQuery);

  @Nonnull
  UpdateDto changeUpdate(@Nonnull ChangeUpdateCommand command);

  @Nonnull
  CursoredPageDto<UpdateDto> listUpdates(@Nonnull Query<Update, UpdateCursor> query);
}
