/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview;

import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEventPublisher;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignmentprogressreview.events.AssignmentProgressReviewEvent;

public interface AssignmentProgressReviewEventPublisher
    extends DomainEventPublisher<AssignmentProgressReviewIdExt, AssignmentProgressReviewEvent> {}
