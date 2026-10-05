/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.util.validation.collection;

import jakarta.annotation.Nonnull;
import java.util.Collection;
import org.codeberg.lorenzosm.projectmanager.common.util.validation.Validation;

public interface CollectionValidate<C extends Collection<E>, E> {

  @Nonnull
  Validation<C> containsInAnyOrderElementsOf(@Nonnull C value);
}
