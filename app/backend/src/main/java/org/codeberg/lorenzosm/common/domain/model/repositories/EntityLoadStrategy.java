/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.domain.model.repositories;

import jakarta.annotation.Nonnull;

/** Represents a strategy to load related entities from the repository. */
public interface EntityLoadStrategy<S> {

  @Nonnull
  String strategyId() throws NoLoadStrategyException;

  /** Indicates that the default load strategy must be taken. */
  final class NoLoadStrategy<S> implements EntityLoadStrategy<S> {

    private static final NoLoadStrategy<?> NO_LOAD_STRATEGY = new NoLoadStrategy<>();

    @SuppressWarnings("unchecked")
    public static <S> @Nonnull NoLoadStrategy<S> instance() {
      return (NoLoadStrategy<S>) NO_LOAD_STRATEGY;
    }

    @Override
    public @Nonnull String strategyId() throws NoLoadStrategyException {
      throw new NoLoadStrategyException();
    }
  }
}
