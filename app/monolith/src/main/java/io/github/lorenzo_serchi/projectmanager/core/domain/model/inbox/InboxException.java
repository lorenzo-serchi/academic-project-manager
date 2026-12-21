/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public class InboxException extends DomainException {

  public InboxException(@Nonnull InboxError inboxError, Serializable... args) {
    super(inboxError, args);
  }

  public static @Nonnull InboxException ofNotFoundForUser(@Nonnull User user) {
    return new InboxException(InboxError.NOT_FOUND, user.getUserId().toString());
  }

  public static @Nonnull InboxException ofNotFoundForUserWithId(@Nonnull UserIdExt userId) {
    return new InboxException(InboxError.NOT_FOUND, userId.toString());
  }

  public static @Nonnull InboxException ofEntryNotFound(@Nonnull UpdateIdExt updateId) {
    return new InboxException(InboxError.ENTRY_NOT_FOUND, updateId.toString());
  }

  public static @Nonnull InboxException ofEntryNotFound(@Nonnull String updateIdString) {
    return new InboxException(InboxError.ENTRY_NOT_FOUND, updateIdString);
  }

  public static @Nonnull InboxException ofEntryAlreadySeen() {
    return new InboxException(InboxError.ENTRY_ALREADY_SEEN);
  }

  public static @Nonnull InboxException ofUpdateAlreadyExistsInInbox() {
    return new InboxException(InboxError.ENTRY_EXISTS_WITH_UPDATE);
  }

  public static @Nonnull InboxException ofSubscriptionWithTypeExists() {
    return new InboxException(InboxError.SUBSCRIPTION_EXISTS_WITH_TYPE);
  }

  // TODO [api] this should contain which type is not allowed. However UpdateType cannot just be
  //  serialized (e.g., #toString()); instead, it would first need to go through UpdateTypeMapper
  //  to obtain an UpdateTypeDto. This is a wide-spread issue with how Domain Errors are mapped
  //  to HttpProblems.
  public static @Nonnull InboxException ofSubscriptionTypeNotAllowed() {
    return new InboxException(InboxError.SUBSCRIPTION_TYPE_NOT_ALLOWED);
  }

  public static @Nonnull InboxException ofCannotSetEntryToUnseen() {
    return new InboxException(InboxError.CANNOT_SET_ENTRY_TO_UNSEEN);
  }

  /** Errors that may occur in the context of an inbox. */
  public enum InboxError implements DomainError {
    /** The inbox could not be found. */
    NOT_FOUND("inbox.not_found"),

    /** The inbox entry could not be found. */
    ENTRY_NOT_FOUND("inbox.entry.not_found"),

    /** The inbox entry is already marked as seen. */
    ENTRY_ALREADY_SEEN("inbox.entry.already_seen"),

    /** An entry with the provided update already exists in the inbox. */
    ENTRY_EXISTS_WITH_UPDATE("inbox.entry.exists_with_update"),

    /** The subscription with the provided type already exists. */
    SUBSCRIPTION_EXISTS_WITH_TYPE("inbox.subscription.exists_with_type"),

    /** The preference type is not allowed for the inbox. */
    SUBSCRIPTION_TYPE_NOT_ALLOWED("inbox.subscription.type_not_allowed"),

    /** Cannot set an inbox entry as not seen. */
    CANNOT_SET_ENTRY_TO_UNSEEN("inbox.entry.cannot_unmark_as_seen");

    private final String errorId;

    InboxError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
