/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.spacemember.internal;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.util.CursoredPage;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;

public interface SpaceMemberQueryRepository {

  @Nonnull
  CursoredPage<SpaceMemberEntityDto> findAll(@Nonnull Query<SpaceMember> query);
}
