/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.inbox.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;

public record InboxFetchRequest(@Valid @BeanParam InboxFetchOptionsDto fetchOptions) {

  public static @Nonnull InboxFetchRequest ofDefault() {
    return new InboxFetchRequest(InboxFetchOptionsDto.ofDefault());
  }
}
