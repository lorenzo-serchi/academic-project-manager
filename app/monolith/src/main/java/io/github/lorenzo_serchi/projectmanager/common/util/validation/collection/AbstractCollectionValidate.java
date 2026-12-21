/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util.validation.collection;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Collection;
import io.github.lorenzo_serchi.projectmanager.common.util.validation.Validation;

public class AbstractCollectionValidate<C extends Collection<E>, E> {
  protected final C target;
  protected final String targetName;

  protected AbstractCollectionValidate(@Nonnull C target, @Nullable String targetName) {
    this.target = target;
    this.targetName = targetName;
  }

  public final @Nonnull Validation<C> containsInAnyOrderElementsOf(@Nonnull C value) {
    if (target.containsAll(value)) {
      return Validation.ofSuccess(target);
    } else {
      return Validation.ofFailure(
          target,
          () ->
              new IllegalArgumentException(
                  targetName != null
                      ? String.format(
                          "The collection %s for the parameter %s does not contain all elements of %s",
                          this.target, this.targetName, value)
                      : String.format(
                          "The collection %s does not contain all elements of %s",
                          this.target, value)));
    }
  }
}
