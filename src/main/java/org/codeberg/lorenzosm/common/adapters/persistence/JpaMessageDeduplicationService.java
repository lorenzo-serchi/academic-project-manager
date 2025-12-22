/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.persistence;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import org.codeberg.lorenzosm.common.util.MessageDeduplicationService;
import org.codeberg.lorenzosm.common.util.MessageExistsException;
import org.hibernate.exception.ConstraintViolationException;

@TransactionScoped
public class JpaMessageDeduplicationService implements MessageDeduplicationService {

  private final EntityManager em;

  @Inject
  public JpaMessageDeduplicationService(@Nonnull EntityManager em) {
    this.em = em;
  }

  // FIXME: [performance] this grows indefinitely. Implement periodic cleanup job.
  @Override
  public void markProcessed(@Nonnull String messageId, @Nonnull String subscriberId) {
    final ProcessedMessage processedMessage = new ProcessedMessage(messageId, subscriberId);
    try {
      em.persist(processedMessage);
    } catch (ConstraintViolationException e) {
      if (e.getKind() == ConstraintViolationException.ConstraintKind.UNIQUE) {
        throw new MessageExistsException();
      }
    }
  }
}
