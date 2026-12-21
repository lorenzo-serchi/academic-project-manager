/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember;

import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember.SpaceMemberLoadableField;

public interface SpaceMemberRepository
    extends Repository<SpaceMember, SpaceMemberIdExt, SpaceMemberLoadableField> {}
