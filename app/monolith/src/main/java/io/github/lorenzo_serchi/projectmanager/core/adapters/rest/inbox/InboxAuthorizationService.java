/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.inbox;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.AuthzUtils;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.inbox.in.InboxUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class InboxAuthorizationService {

  private final AuthzUtils authzUtils;

  @Inject
  InboxAuthorizationService(@Nonnull AuthzUtils authzUtils) {
    this.authzUtils = authzUtils;
  }

  @Nonnull
  UserIdExt authorizeInboxFetchQuery() {
    return authzUtils.assertAuthenticated();
  }

  @Nonnull
  UserIdExt assertAuthenticated() {
    return authzUtils.assertAuthenticated();
  }

  @Nonnull
  InboxUpdateCommand authorizeInboxWrite(@Nonnull InboxUpdateCommand updateCmd) {
    authzUtils.assertAuthenticated();
    return updateCmd;
  }

  @Nonnull
  UserIdExt authorizeInboxEntryUpdate() {
    return authzUtils.assertAuthenticated();
  }

  @Nonnull
  UserIdExt authorizeInboxEntryListQuery() {
    return authzUtils.assertAuthenticated();
  }
}
