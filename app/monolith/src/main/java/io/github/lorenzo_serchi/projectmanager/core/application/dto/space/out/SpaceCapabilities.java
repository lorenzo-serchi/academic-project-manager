/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.Capability;

public record SpaceCapabilities<C extends Capability<?>>(
    @Nullable MembershipCapabilities<C> membershipCapabilities,
    @Nullable UpdateCapabilities<C> updateCapabilities,
    @Nullable C canCreateLabel,
    @Nullable C canCreateDraftedTask,
    @Nullable C canCreateNonDraftedTask,
    @Nullable C canCreateTeam,
    @Nullable C canCreateAnnouncement,
    @Nullable C canCreateFaq) {

  public record MembershipCapabilities<C extends Capability<?>>(
      @Nonnull C canJoin, @Nonnull C canRejoin, @Nonnull C canLeave) {
    public MembershipCapabilities {
      Objects.requireNonNull(canJoin);
      Objects.requireNonNull(canRejoin);
      Objects.requireNonNull(canLeave);
    }
  }

  public record UpdateCapabilities<C extends Capability<?>>(
      @Nonnull C canChangeCandidatePassword,
      @Nonnull C canChangeAdvisorPassword,
      @Nonnull C canChangeName,
      @Nonnull C canChangeDescription,
      @Nonnull C canLock,
      @Nonnull C canUnlock,
      @Nonnull C canShow,
      @Nonnull C canHide,
      @Nonnull C canTombstone) {
    public UpdateCapabilities {
      Objects.requireNonNull(canChangeCandidatePassword);
      Objects.requireNonNull(canChangeAdvisorPassword);
      Objects.requireNonNull(canChangeName);
      Objects.requireNonNull(canChangeDescription);
      Objects.requireNonNull(canLock);
      Objects.requireNonNull(canUnlock);
      Objects.requireNonNull(canShow);
      Objects.requireNonNull(canHide);
      Objects.requireNonNull(canTombstone);
    }
  }
}
