/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember;

import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.Repository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.teammember.TeamMember.TeamMemberLoadableField;

public interface TeamMemberRepository
    extends Repository<TeamMember, TeamMemberIdExt, TeamMemberLoadableField> {}
