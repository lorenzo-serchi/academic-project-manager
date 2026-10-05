/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.messagededup;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"message_id", "subscriber_id"}))
public class ProcessedMessage extends AbstractBaseEntity {

  private @NotEmpty String messageId;

  private @NotEmpty String subscriberId;

  private @NotNull @PastOrPresent Instant processedAt;

  protected ProcessedMessage() {}

  public ProcessedMessage(
      @Nonnull String messageId, @Nonnull String subscriberId, @Nonnull Instant now) {
    this.messageId = Objects.requireNonNull(messageId);
    this.subscriberId = Objects.requireNonNull(subscriberId);
    this.processedAt = now;
  }

  public @Nonnull String getMessageId() {
    return messageId;
  }

  public @Nonnull String getSubscriberId() {
    return subscriberId;
  }

  public @Nonnull Instant getProcessedAt() {
    return processedAt;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), messageId, subscriberId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ProcessedMessage that)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(messageId, that.messageId)
        && Objects.equals(subscriberId, that.subscriberId);
  }
}
