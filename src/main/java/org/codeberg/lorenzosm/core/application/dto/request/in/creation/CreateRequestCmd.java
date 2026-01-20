/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.request.in.creation;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.core.domain.model.request.RequestMessage;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

public abstract sealed class CreateRequestCmd
    permits CreateAssignmentProgressReviewRequestCmd,
        CreateTeamJoinRequestCmd,
        CreateTaskAssignmentRequestCmd,
        CreateTeamVerificationRequestCmd {

  private final RequestMessage message;
  private final UserId requesterUserId;

  protected <B extends Builder<B>> CreateRequestCmd(@Nonnull Builder<B> builder) {
    this.message = Objects.requireNonNull(builder.message);
    this.requesterUserId = Objects.requireNonNull(builder.requesterUserId);
  }

  public @Nonnull RequestMessage message() {
    return message;
  }

  public @Nonnull UserId requesterUserId() {
    return requesterUserId;
  }

  public abstract static class Builder<B extends Builder<B>> {

    private RequestMessage message;
    private UserId requesterUserId;

    protected Builder() {}

    @SuppressWarnings("unchecked")
    protected B self() {
      return (B) this;
    }

    public B message(@Nonnull RequestMessage message) {
      this.message = message;
      return self();
    }

    public B requesterUserId(@Nonnull UserId requesterUserId) {
      this.requesterUserId = requesterUserId;
      return self();
    }

    public abstract @Nonnull CreateRequestCmd build();
  }
}
