/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.application.LockType;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.EntityLoadableField;

public final class EntityLoadStrategy<F extends EntityLoadableField> {

  private static final Tombstoned DEFAULT_TOMBSTONED = Tombstoned.EXCLUDE;
  private static final LockType DEFAULT_LOCK_TYPE = LockType.NONE;

  private final Set<F> fieldsToLoad;
  private final Tombstoned tombstoned;
  private final LockType lockType;

  private EntityLoadStrategy(@Nonnull LockType lockType) {
    this.fieldsToLoad = emptySet();
    this.tombstoned = DEFAULT_TOMBSTONED;
    this.lockType = lockType;
  }

  private EntityLoadStrategy(@Nonnull Loading<F> builder) {
    this.fieldsToLoad = Set.copyOf(builder.fieldsToLoad);
    this.tombstoned = Objects.requireNonNull(builder.tombstoned);
    this.lockType = Objects.requireNonNull(builder.lockType);
  }

  @SuppressWarnings("unchecked")
  public static <F extends EntityLoadableField>
      @Nonnull EntityLoadStrategy<F> ofIncludingTombstoned() {
    return (EntityLoadStrategy<F>) Loading.with(emptySet()).includingTombstoned().build();
  }

  public static <F extends EntityLoadableField> @Nonnull Loading<F> copyOf(
      @Nonnull EntityLoadStrategy<F> other) {
    final Loading<F> builder = Loading.with(other.fieldsToLoad);
    builder.tombstoned = other.tombstoned;
    builder.lockType = other.lockType;
    return builder;
  }

  /**
   * No fields are loaded with the entity. Tombstoned entities are excluded. No locking is applied.
   *
   * @see Tombstoned
   * @see LockType
   */
  @SuppressWarnings("unchecked")
  public static <F extends EntityLoadableField> @Nonnull EntityLoadStrategy<F> ofDefault() {
    return (EntityLoadStrategy<F>) Loading.with(emptySet()).build();
  }

  public @Nonnull Set<F> fieldsToLoad() {
    return fieldsToLoad;
  }

  public @Nonnull Tombstoned tombstoned() {
    return tombstoned;
  }

  public @Nonnull LockType lockType() {
    return lockType;
  }

  public static class Locking {

    private Locking() {}

    public static <F extends EntityLoadableField> @Nonnull EntityLoadStrategy<F> with(
        @Nonnull LockType lockType) {
      return new EntityLoadStrategy<>(lockType);
    }
  }

  public static class Loading<F extends EntityLoadableField> {
    private final Set<F> fieldsToLoad;
    private Tombstoned tombstoned = DEFAULT_TOMBSTONED;
    private LockType lockType = DEFAULT_LOCK_TYPE;

    private Loading(@Nonnull Set<F> fieldsToLoad) {
      this.fieldsToLoad = new HashSet<>(fieldsToLoad);
    }

    public static <F extends EntityLoadableField> @Nonnull Loading<F> with(
        @Nonnull Set<F> fieldsToLoad) {
      return new Loading<>(fieldsToLoad);
    }

    public static <F extends EntityLoadableField> @Nonnull Loading<F> with(@Nonnull F fieldToLoad) {
      return new Loading<>(Set.of(fieldToLoad));
    }

    public @Nonnull Loading<F> andWith(@Nonnull Set<F> fieldsToLoad) {
      this.fieldsToLoad.addAll(fieldsToLoad);
      return this;
    }

    public @Nonnull Loading<F> andWith(@Nonnull F fieldToLoad) {
      fieldsToLoad.add(fieldToLoad);
      return this;
    }

    public @Nonnull Loading<F> includingTombstoned() {
      this.tombstoned = Tombstoned.INCLUDE;
      return this;
    }

    public @Nonnull Loading<F> excludingTombstoned() {
      this.tombstoned = Tombstoned.EXCLUDE;
      return this;
    }

    public @Nonnull Loading<F> onlyLoadingTombstoned() {
      this.tombstoned = Tombstoned.ONLY;
      return this;
    }

    public @Nonnull Loading<F> lockingWith(@Nonnull LockType lockType) {
      this.lockType = lockType;
      return this;
    }

    public @Nonnull EntityLoadStrategy<F> build() {
      return new EntityLoadStrategy<>(this);
    }
  }
}
