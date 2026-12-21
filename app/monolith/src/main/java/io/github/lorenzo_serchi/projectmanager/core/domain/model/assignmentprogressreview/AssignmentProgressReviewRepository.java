/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview;

import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.AssignmentProgressReview.AssignmentProgressReviewLoadableField;

public interface AssignmentProgressReviewRepository
    extends Repository<
        AssignmentProgressReview,
        AssignmentProgressReviewIdExt,
        AssignmentProgressReviewLoadableField> {}
