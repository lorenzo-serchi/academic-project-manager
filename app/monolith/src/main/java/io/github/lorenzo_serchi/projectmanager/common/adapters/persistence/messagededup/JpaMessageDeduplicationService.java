/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.messagededup;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import java.time.Clock;
import io.github.lorenzo_serchi.projectmanager.common.application.util.MessageDeduplicationService;
import io.github.lorenzo_serchi.projectmanager.common.application.util.MessageExistsException;
import org.hibernate.exception.ConstraintViolationException;

@TransactionScoped
public class JpaMessageDeduplicationService implements MessageDeduplicationService {

  private final EntityManager em;
  private final Clock clock;

  @Inject
  public JpaMessageDeduplicationService(@Nonnull EntityManager em, @Nonnull Clock clock) {
    this.em = em;
    this.clock = clock;
  }

  // FIXME [performance] this grows indefinitely. Implement a periodic cleanup job.
  @Override
  public void markProcessed(@Nonnull String messageId, @Nonnull String subscriberId) {
    final ProcessedMessage processedMessage =
        new ProcessedMessage(messageId, subscriberId, clock.instant());
    try {
      em.persist(processedMessage);
    } catch (ConstraintViolationException e) {
      if (e.getKind() == ConstraintViolationException.ConstraintKind.UNIQUE) {
        throw new MessageExistsException();
      }
    }
  }
}
