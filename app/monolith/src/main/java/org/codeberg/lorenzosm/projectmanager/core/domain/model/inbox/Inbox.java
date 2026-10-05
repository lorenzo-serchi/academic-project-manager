/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt_;

@Entity
public class Inbox extends AbstractBaseEntity {

  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(unique = true)
  private @NotNull User user;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserIdExt_.ID, column = @Column(name = "user_id_ext"))
  private @NotNull UserIdExt userId;

  @OneToMany(
      mappedBy = InboxSubscription_.INBOX,
      cascade = {CascadeType.PERSIST, CascadeType.REMOVE},
      orphanRemoval = true)
  private @NotNull Set<InboxSubscription> subscriptions;

  private int unseenUpdatesCount;

  protected Inbox() {}

  private Inbox(@Nonnull Builder builder) {
    this.user = Objects.requireNonNull(builder.user);
    this.userId = user.getUserId();
    this.subscriptions = emptySet();
    this.unseenUpdatesCount = 0;
  }

  public static Builder newBuilder(@Nonnull User user) {
    return new Builder(user);
  }

  public @Nonnull User getUser() {
    return user;
  }

  public @Nonnull UserIdExt getUserId() {
    return userId;
  }

  public @Nonnull Set<InboxSubscription> getSubscriptions() {
    return Set.copyOf(subscriptions);
  }

  private void setSubscriptions(@Nonnull Set<UpdateType> updateTypes) {
    this.subscriptions =
        updateTypes.stream()
            .map(type -> new InboxSubscription(this, type))
            .collect(Collectors.toSet());
  }

  public int getUnseenUpdatesCount() {
    return unseenUpdatesCount;
  }

  public void increaseUnseenUpdates() {
    this.unseenUpdatesCount++;
  }

  public void decreaseUnseenUpdates() {
    this.unseenUpdatesCount--;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), userId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Inbox inbox)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(userId, inbox.userId);
  }

  public enum InboxLoadableField implements EntityLoadableField {
    USER,
    USER_ROLES,
    SUBSCRIPTIONS
  }

  public static final class Builder {

    private final User user;
    private Set<UpdateType> subscriptionTypes = new HashSet<>();

    private Builder(@Nonnull User user) {
      this.user = user;
    }

    public Builder subscribeTo(@Nonnull Set<UpdateType> subscriptionTypes) {
      this.subscriptionTypes = subscriptionTypes;
      return this;
    }

    public @Nonnull Inbox build() {
      final Inbox inbox = new Inbox(this);
      inbox.setSubscriptions(subscriptionTypes);
      return inbox;
    }
  }
}
