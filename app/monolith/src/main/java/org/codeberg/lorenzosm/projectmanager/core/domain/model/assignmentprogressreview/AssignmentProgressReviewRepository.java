/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview;

import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.Repository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview.AssignmentProgressReviewLoadableField;

public interface AssignmentProgressReviewRepository
    extends Repository<
        AssignmentProgressReview,
        AssignmentProgressReviewIdExt,
        AssignmentProgressReviewLoadableField> {}
