/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.Selection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.util.TypeRef;

// FIXME [readability] there could be a #setTuple method, such that it wouldn't have to be passed
//  to every call of #get, #getOrNull
public abstract class JpaAbstractBaseProjection {

  private final List<Selection<?>> selections;
  private final Map<Key, JpaAbstractBaseProjection> childProjections;
  private String alias;

  protected <B extends Builder<B>> JpaAbstractBaseProjection(@Nonnull Builder<B> builder) {
    selections = Objects.requireNonNull(builder.selections);
    childProjections = Objects.requireNonNull(builder.childProjections);
    alias = null;
  }

  private @Nonnull String getFullAlias(@Nonnull String alias) {
    return this.alias == null ? alias : this.alias + "_" + alias;
  }

  public <T> @Nonnull T get(@Nonnull String alias, @Nonnull Class<T> type, @Nonnull Tuple tuple) {
    return tuple.get(getFullAlias(alias), type);
  }

  public <T> @Nullable T getOrNull(
      @Nonnull String alias, @Nonnull Class<T> type, @Nonnull Tuple tuple) {
    try {
      return tuple.get(getFullAlias(alias), type);
    } catch (IllegalArgumentException ignored) {
      return null;
    }
  }

  public void prefix(@Nonnull String prefix) {
    for (Selection<?> selection : selections) {
      final String selectionAlias = selection.getAlias();
      selection.alias(prefix + "_" + selectionAlias);
    }
    for (JpaAbstractBaseProjection projection : childProjections.values()) {
      projection.prefix(prefix);
    }
    this.alias = this.alias == null ? prefix : prefix + "_" + this.alias;
  }

  public @Nonnull List<Selection<?>> getSelections() {
    final List<Selection<?>> allSelections = new ArrayList<>(this.selections);
    for (JpaAbstractBaseProjection projection : childProjections.values()) {
      allSelections.addAll(projection.getSelections());
    }
    return allSelections;
  }

  public @Nullable String getAlias() {
    return alias;
  }

  @SuppressWarnings("unchecked")
  public <P extends JpaAbstractBaseProjection> @Nullable P getOrNull(
      @Nonnull String alias, @Nonnull TypeRef<P> projectionType) {
    return (P) this.childProjections.get(new Key(projectionType, alias));
  }

  @SuppressWarnings("unchecked")
  public <E1 extends BaseEntity<?>, P extends JpaAbstractBaseProjection> @Nonnull P get(
      @Nonnull String alias, @Nonnull TypeRef<P> projectionType) {
    return (P) Objects.requireNonNull(this.childProjections.get(new Key(projectionType, alias)));
  }

  private record Key(
      @Nonnull TypeRef<? extends JpaAbstractBaseProjection> projectionType,
      @Nonnull String alias) {}

  public static class Builder<B extends Builder<B>> {

    private final List<Selection<?>> selections = new ArrayList<>();
    private final Map<Key, JpaAbstractBaseProjection> childProjections = new HashMap<>();

    protected Builder() {}

    @SuppressWarnings("unchecked")
    protected B self() {
      return (B) this;
    }

    public <P extends JpaAbstractBaseProjection> B addProjection(
        @Nonnull P projection, @Nonnull TypeRef<P> projectionType, @Nonnull String alias) {
      projection.prefix(alias);
      final Key key = new Key(projectionType, alias);
      this.childProjections.put(key, projection);
      return self();
    }

    public B addSelection(@Nonnull Selection<?> selection) {
      this.selections.add(selection);
      return self();
    }

    public B addSelections(@Nonnull List<Selection<?>> selections) {
      this.selections.addAll(selections);
      return self();
    }

    public B addSelections(@Nonnull Selection<?>... selections) {
      this.selections.addAll(List.of(selections));
      return self();
    }
  }
}
