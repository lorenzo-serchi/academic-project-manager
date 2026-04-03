/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.inbox;

import jakarta.annotation.Nonnull;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyEnumerated;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.common.domain.model.events.DomainEvent;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.core.domain.model.inbox.Update.UpdateType;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId_;

@Entity
@NamedEntityGraph(name = Inbox.WITH_USER, attributeNodes = @NamedAttributeNode(value = "user"))
@NamedEntityGraph(
    name = Inbox.WITH_PREFERENCES,
    attributeNodes = @NamedAttributeNode(value = "updatePreferences"))
public class Inbox extends AggregateRoot<InboxId, DomainEvent<InboxId>> {

  static final String WITH_USER = "graph.Inbox.withUser";
  static final String WITH_PREFERENCES = "graph.Inbox.withPreferences";

  private static final Map<UpdateType, Boolean> DEFAULT_UPDATE_PREFERENCES;

  static {
    final Map<UpdateType, Boolean> preferences = new EnumMap<>(UpdateType.class);
    for (UpdateType type : UpdateType.values()) {
      preferences.put(type, true);
    }
    DEFAULT_UPDATE_PREFERENCES = Map.copyOf(preferences);
  }

  @Embedded
  private @NotNull InboxId inboxId;

  @OneToOne(optional = false, fetch = FetchType.LAZY)
  @JoinColumn(unique = true)
  private @NotNull User user;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserId_.ID, column = @Column(name = "user_id_ext"))
  private @NotNull UserId userId;

  @ElementCollection
  @CollectionTable(name = "inbox_update_preference")
  @MapKeyEnumerated(EnumType.STRING)
  @MapKeyColumn(name = "preference_type")
  @Column(name = "enabled")
  private @NotNull Map<UpdateType, Boolean> updatePreferences;

  private int unseenUpdatesCount;

  protected Inbox() {}

  public Inbox(@Nonnull InboxId inboxId, @Nonnull User user) {
    this.inboxId = Objects.requireNonNull(inboxId);
    this.user = Objects.requireNonNull(user);
    this.userId = user.getUserId();
    this.updatePreferences = new EnumMap<>(DEFAULT_UPDATE_PREFERENCES);
    this.unseenUpdatesCount = 0;
  }

  public void setPreference(@Nonnull UpdateType preference, boolean value) {
    updatePreferences.put(preference, value);
  }

  public @Nonnull InboxId getInboxId() {
    return inboxId;
  }

  public @Nonnull User getUser() {
    return user;
  }

  public @Nonnull UserId getUserId() {
    return userId;
  }

  public @Nonnull Map<UpdateType, Boolean> getUpdatePreferences() {
    return Map.copyOf(updatePreferences);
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
  public boolean equals(Object o) {
    if (!(o instanceof Inbox inbox)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(inboxId, inbox.inboxId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), inboxId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Inbox.class.getSimpleName() + "[", "]")
        .add("inboxId=" + inboxId)
        .toString();
  }

  public enum LoadStrategy implements EntityLoadStrategy<Inbox> {
    /** Load the inbox alongside the user. */
    LOAD_WITH_USER(WITH_USER),

    /** Load the inbox alongside its preferences. */
    LOAD_WITH_PREFERENCES(WITH_PREFERENCES);

    private final String strategyId;

    LoadStrategy(@Nonnull String strategyId) {
      this.strategyId = strategyId;
    }

    @Override
    public @Nonnull String strategyId() {
      return strategyId;
    }
  }
}
