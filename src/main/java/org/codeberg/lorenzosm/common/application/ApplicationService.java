/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;

public interface ApplicationService<E extends AbstractBaseEntity> {

  boolean existsToSatisfy(@Nonnull Specification<E> specification);
}
