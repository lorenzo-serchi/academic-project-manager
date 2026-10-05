/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember;

import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.Repository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;

public interface SpaceMemberRepository
    extends Repository<SpaceMember, SpaceMemberIdExt, SpaceMemberLoadableField> {}
