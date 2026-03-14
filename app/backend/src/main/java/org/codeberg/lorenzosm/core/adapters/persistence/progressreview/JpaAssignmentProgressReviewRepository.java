/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.progressreview;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.TransactionScoped;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;
import org.codeberg.lorenzosm.core.domain.model.progressreview.AssignmentProgressReview;
import org.codeberg.lorenzosm.core.domain.model.progressreview.AssignmentProgressReviewRepository;

@TransactionScoped
public class JpaAssignmentProgressReviewRepository
    extends JpaBaseRepository<AssignmentProgressReview, BaseCursor<AssignmentProgressReview>>
    implements AssignmentProgressReviewRepository {

  @Inject
  public JpaAssignmentProgressReviewRepository(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig config) {
    super(em, config);
  }
}
