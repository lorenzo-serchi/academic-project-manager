/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DbConstraints;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.DomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.EntityLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry.InboxEntryId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxEntry_.InboxEntryId_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.inbox.InboxException.InboxError;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_INBOX_ENTRY_INBOX_ID_UPDATE_ID,
            columnNames = {"inbox_id", "update_id"}))
public class InboxEntry implements BaseEntity<InboxEntryId> {

  // Domain Assertions
  public static final DomainAssertion<InboxEntry> seeing =
      (inboxEntry, runner) -> {
        if (inboxEntry.seenAt != null) {
          runner.addException(InboxException::ofEntryAlreadySeen);
        }
      };

  @EmbeddedId private @NotNull InboxEntryId inboxEntryId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @MapsId(value = InboxEntryId_.INBOX_ID)
  private @NotNull Inbox inbox;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @MapsId(value = InboxEntryId_.UPDATE_ID)
  private @NotNull Update update;

  private @PastOrPresent Instant seenAt;

  protected InboxEntry() {}

  public InboxEntry(@Nonnull Inbox inbox, @Nonnull Update update) {
    this.inbox = Objects.requireNonNull(inbox);
    this.update = Objects.requireNonNull(update);
    this.inboxEntryId = new InboxEntryId(inbox.getId(), update.getId());
  }

  public void markAsSeen(@Nonnull Instant now) {
    if (seeing.isGrantedFor(this, notThrowingOn(InboxError.ENTRY_ALREADY_SEEN))) {
      seenAt = now;
    }
  }

  public @Nonnull Inbox getInbox() {
    return inbox;
  }

  public @Nonnull Update getUpdate() {
    return update;
  }

  public boolean isSeen() {
    return seenAt != null;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), inboxEntryId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof InboxEntry that)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(inboxEntryId, that.inboxEntryId);
  }

  @Override
  public @Nullable InboxEntryId getId() {
    return inboxEntryId;
  }

  @Override
  public @Nonnull InboxEntryId getIdNonNull() {
    if (inboxEntryId == null) {
      throw new NoSuchElementException("Inbox entry identifier not set");
    }
    return inboxEntryId;
  }

  public enum InboxEntryLoadableField implements EntityLoadableField {
    INBOX,
    UPDATE
  }

  @Embeddable
  public record InboxEntryId(
      // the ids are potentially null at creation, before either Inbox or Update are persisted
      @Column(name = "inbox_id", nullable = false, insertable = false, updatable = false) @Nullable
          Long inboxId,
      @Column(name = "update_id", nullable = false, insertable = false, updatable = false) @Nullable
          Long updateId)
      implements Comparable<InboxEntryId> {

    private static final Comparator<Long> NULLS_LAST = Comparator.nullsLast(Long::compareTo);
    private static final Comparator<InboxEntryId> ORDER =
        Comparator.comparing(InboxEntryId::inboxId, NULLS_LAST)
            .thenComparing(InboxEntryId::updateId, NULLS_LAST);

    @Override
    public int compareTo(@Nonnull InboxEntryId that) {
      return ORDER.compare(this, that);
    }
  }
}
