/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.in.command.creation;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

public abstract sealed class RequestCreationCmd
    permits AssignmentProgressReviewRequestCreationCmd,
        TeamJoinRequestCreationCmd,
        TaskAssignmentRequestCreationCmd,
        TeamVerificationRequestCreationCmd {

  private final RequestMessage message;
  private final UserIdExt requesterUserId;

  protected <B extends Builder<B>> RequestCreationCmd(@Nonnull Builder<B> builder) {
    this.message = Objects.requireNonNull(builder.message);
    this.requesterUserId = Objects.requireNonNull(builder.requesterUserId);
  }

  public @Nonnull RequestMessage message() {
    return message;
  }

  public @Nonnull UserIdExt requesterUserId() {
    return requesterUserId;
  }

  public abstract static class Builder<B extends Builder<B>> {

    private RequestMessage message;
    private UserIdExt requesterUserId;

    protected Builder() {}

    @SuppressWarnings("unchecked")
    protected B self() {
      return (B) this;
    }

    public B message(@Nonnull RequestMessage message) {
      this.message = message;
      return self();
    }

    public B requesterUserId(@Nonnull UserIdExt requesterUserId) {
      this.requesterUserId = requesterUserId;
      return self();
    }

    public abstract @Nonnull RequestCreationCmd build();
  }
}
