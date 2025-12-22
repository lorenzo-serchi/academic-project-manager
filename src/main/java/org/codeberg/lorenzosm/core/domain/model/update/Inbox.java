/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.update;

import jakarta.annotation.Nonnull;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.FetchType;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyEnumerated;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.common.domain.model.events.DomainEvent;
import org.codeberg.lorenzosm.core.domain.model.update.Update.UpdateType;
import org.codeberg.lorenzosm.core.domain.model.user.User;

@Entity
public class Inbox extends AggregateRoot<InboxId, DomainEvent<InboxId>> {

  @Embedded
  private @NotNull InboxId inboxId;

  @OneToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull User user;

  @ElementCollection
  @CollectionTable(name = "inbox_update_preference")
  @MapKeyEnumerated(EnumType.STRING)
  @MapKeyColumn(name = "preference_type")
  @Column(name = "enabled")
  private @NotNull Map<UpdateType, Boolean> updatePreferences;

  @ElementCollection
  private @NotNull List<Update> updates;

  protected Inbox() {}

  public Inbox(@Nonnull InboxId inboxId, @Nonnull User user) {
    this.inboxId = Objects.requireNonNull(inboxId);
    this.user = Objects.requireNonNull(user);
    this.updatePreferences = new EnumMap<>(UpdateType.class);
    this.updates = new ArrayList<>();
  }

  public void setPreference(@Nonnull UpdateType preference, boolean value) {
    updatePreferences.put(preference, value);
  }

  public @Nonnull Map<UpdateType, Boolean> getUpdatePreferences() {
    return Map.copyOf(updatePreferences);
  }

  public @Nonnull InboxId getInboxId() {
    return inboxId;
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
}
