/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.query;

import io.github.lorenzo_serchi.projectmanager.common.application.QueryRepository;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.query.dto.SpaceMemberEntityDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

public interface SpaceMemberQueryRepository
    extends QueryRepository<SpaceMember, SpaceMemberEntityDto, SpaceMemberListQuery> {}
