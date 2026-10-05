/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember;

import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.Repository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.teammember.TeamMember.TeamMemberLoadableField;

public interface TeamMemberRepository
    extends Repository<TeamMember, TeamMemberIdExt, TeamMemberLoadableField> {}
