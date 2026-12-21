/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import java.util.Set;

public class Capability<R> {

  private final boolean granted;

  private final Set<R> denialReasons;

  protected Capability(boolean granted, @Nullable Set<R> denialReasons) {
    this.granted = granted;
    this.denialReasons = denialReasons != null ? Set.copyOf(denialReasons) : null;
    if (granted && denialReasons != null) {
      throw new IllegalArgumentException(
          "Capability cannot simultaneously be granted and have a non-null set of denial reasons.");
    }
  }

  public boolean isGranted() {
    return granted;
  }

  /** The reason(s) why the capability is denied, or {@code null} if it is granted. */
  public @Nullable Set<R> getDenialReasons() {
    return denialReasons;
  }

  /** The reason(s) why the capability is denied, or {@code null} if it is granted. */
  protected @Nullable Set<R> getDenialReasonsInternal() {
    return denialReasons;
  }

  public void ifGranted(@Nonnull Runnable runnable) {
    if (granted) {
      runnable.run();
    }
  }
}
