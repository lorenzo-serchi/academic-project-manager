/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction;

import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resourceaction.ResourceAction.ResourceActionLoadableField;

public interface ResourceActionRepository
    extends Repository<ResourceAction, ResourceActionIdExt, ResourceActionLoadableField> {}
