/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util.validation.collection;

import jakarta.annotation.Nonnull;
import java.util.Collection;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validation;

public interface CollectionValidate<C extends Collection<E>, E> {

  @Nonnull
  Validation<C> containsInAnyOrderElementsOf(@Nonnull C value);
}
