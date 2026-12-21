/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import java.util.NoSuchElementException;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DbConstraints;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxSubscription.InboxSubscriptionId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxSubscription_.InboxSubscriptionId_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.Update.UpdateType;

// FIXME [maintainability] this class is an Entity only for convenience when writing JPQL, however
//  it should be an Embeddable (since it shares the inbox's lifecycle) - an  Element Collection of
//  UpdateType in this case.
@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_INBOX_SUBSCRIPTION_INBOX_ID_TYPE,
            columnNames = {"inbox_id", "type"}))
public class InboxSubscription implements BaseEntity<InboxSubscriptionId> {

  @EmbeddedId private @NotNull InboxSubscriptionId subscriptionId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @MapsId(InboxSubscriptionId_.INBOX_ID)
  private @NotNull Inbox inbox;

  protected InboxSubscription() {}

  public InboxSubscription(@Nonnull Inbox inbox, @Nonnull UpdateType type) {
    this.inbox = Objects.requireNonNull(inbox);
    this.subscriptionId = new InboxSubscriptionId(inbox.getId(), type);
  }

  public @Nonnull Inbox getInbox() {
    return inbox;
  }

  public @Nonnull UpdateType getType() {
    return subscriptionId.type;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), subscriptionId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof InboxSubscription that)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(subscriptionId, that.subscriptionId);
  }

  @Override
  public InboxSubscriptionId getId() {
    return subscriptionId;
  }

  @Override
  public @Nonnull InboxSubscriptionId getIdNonNull() {
    if (subscriptionId == null) {
      throw new NoSuchElementException("Inbox subscription identifier not set");
    }
    return subscriptionId;
  }

  @Embeddable
  public record InboxSubscriptionId(
      // the id is potentially null at creation, before Inbox is persisted
      @Column(name = "inbox_id", insertable = false, updatable = false) @Nullable Long inboxId,
      @Enumerated(EnumType.STRING)
          @Nonnull
          @Column(name = "type", insertable = false, updatable = false)
          UpdateType type) {}
}
