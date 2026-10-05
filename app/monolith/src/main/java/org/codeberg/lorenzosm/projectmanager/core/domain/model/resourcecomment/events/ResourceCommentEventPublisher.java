/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.events;

import org.codeberg.lorenzosm.projectmanager.common.domain.model.events.DomainEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;

public interface ResourceCommentEventPublisher
    extends DomainEventPublisher<ResourceCommentIdExt, ResourceCommentEvent> {}
