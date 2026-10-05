/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview;

import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.DomainEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignmentprogressreview.events.AssignmentProgressReviewEvent;

public interface AssignmentProgressReviewEventPublisher
    extends DomainEventPublisher<AssignmentProgressReviewIdExt, AssignmentProgressReviewEvent> {}
