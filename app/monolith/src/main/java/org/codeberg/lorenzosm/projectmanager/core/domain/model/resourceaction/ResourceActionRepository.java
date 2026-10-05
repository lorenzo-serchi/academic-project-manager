/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction;

import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.Repository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceAction.ResourceActionLoadableField;

public interface ResourceActionRepository
    extends Repository<ResourceAction, ResourceActionIdExt, ResourceActionLoadableField> {}
