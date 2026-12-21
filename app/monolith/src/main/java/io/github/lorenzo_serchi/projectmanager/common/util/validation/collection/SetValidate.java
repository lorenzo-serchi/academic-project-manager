/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util.validation.collection;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validation;

public final class SetValidate<E> extends AbstractCollectionValidate<Set<E>, E>
    implements CollectionValidate<Set<E>, E> {

  SetValidate(@Nonnull Set<E> target, @Nullable String targetName) {
    super(target, targetName);
  }

  public @Nonnull Validation<Set<E>> containsAll(@Nonnull Set<E> value) {
    return super.containsInAnyOrderElementsOf(value);
  }
}
