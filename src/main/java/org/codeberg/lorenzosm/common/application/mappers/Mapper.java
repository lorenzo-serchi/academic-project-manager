/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.mappers;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.common.application.dto.out.CursoredPageDto;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;

public interface Mapper<E extends EntityDto, A extends ApplicationDto> {

  @Nonnull
  A toListableAppDto(@Nonnull E entityDto);

  /**
   * Converts a cursored page of entity DTOs to a cursored page of application DTOs by calling
   * {@link Mapper#toListableAppDto(E)}.
   */
  @Nonnull
  CursoredPageDto<A> toListableAppDtos(@Nonnull CursoredPage<E> entityDtos);
}
