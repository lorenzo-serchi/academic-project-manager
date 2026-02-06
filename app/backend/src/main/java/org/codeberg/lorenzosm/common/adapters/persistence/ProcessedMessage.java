/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.persistence;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"message_id", "subscriber_id"}))
public class ProcessedMessage extends AbstractBaseEntity {

  @NotEmpty
  private String messageId;

  @NotNull
  @PastOrPresent
  private Instant processedAt;

  @NotEmpty
  private String subscriberId;

  protected ProcessedMessage() {
  }

  public ProcessedMessage(@Nonnull String messageId, @Nonnull String subscriberId) {
    this.messageId = messageId;
    this.processedAt = Instant.now();
    this.subscriberId = subscriberId;
  }

  public @Nonnull String getMessageId() {
    return messageId;
  }

  public @Nonnull Instant getProcessedAt() {
    return processedAt;
  }

  public @Nonnull String getSubscriberId() {
    return subscriberId;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ProcessedMessage that)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(messageId, that.messageId) && Objects.equals(
        subscriberId, that.subscriberId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), messageId, subscriberId);
  }
}
