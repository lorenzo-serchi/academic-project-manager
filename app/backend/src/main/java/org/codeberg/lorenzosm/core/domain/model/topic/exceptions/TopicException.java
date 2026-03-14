/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.topic.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;

public class TopicException extends DomainException {

  private TopicException(@Nonnull DomainError domainError, Serializable... args) {
    super(domainError, args);
  }

  public static @Nonnull TopicException ofCannotChangeTitleOfLockedTopic() {
    return new TopicException(TopicError.LOCKED_TOPIC_FORBIDS_CHANGING_TITLE);
  }

  public static @Nonnull TopicException ofCannotChangeBodyOfLockedTopic() {
    return new TopicException(TopicError.LOCKED_TOPIC_FORBIDS_CHANGING_BODY);
  }

  public static @Nonnull TopicException ofMessageCannotReplyToItself() {
    return new TopicException(TopicError.MESSAGE_CANNOT_REPLY_TO_ITSELF);
  }

  public static @Nonnull TopicException ofMessageCannotHaveMultipleParents() {
    return new TopicException(TopicError.MESSAGE_CANNOT_HAVE_MULTIPLE_PARENTS);
  }

  public static @Nonnull TopicException ofCannotRemoveMessageFromItself() {
    return new TopicException(TopicError.CANNOT_REMOVE_MESSAGE_FROM_ITSELF);
  }

  public enum TopicError implements DomainError {
    LOCKED_TOPIC_FORBIDS_CHANGING_TITLE("topic.locked_forbids_changing_title"),

    LOCKED_TOPIC_FORBIDS_CHANGING_BODY("topic.locked_forbids_changing_body"),

    MESSAGE_CANNOT_REPLY_TO_ITSELF("message.cannot_reply_to_itself"),

    // FIXME: this could be mapped to a 409 (instead of a 403)
    MESSAGE_CANNOT_HAVE_MULTIPLE_PARENTS("message.cannot_have_multiple_parents"),

    CANNOT_REMOVE_MESSAGE_FROM_ITSELF("message.cannot_remove_child_from_itself");

    private final String errorId;

    TopicError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
