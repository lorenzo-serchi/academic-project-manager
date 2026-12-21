/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.NoSuchElementException;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DbConstraints;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractVersionedEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.repository.EntityLoadableField;
import io.github.lorenzo_serchi.projectmanager.common.util.MathUtil;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatistic.SpaceStatisticId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatistic_.SpaceStatisticId_;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_SPACE_STATISTIC_SPACE_ID_TYPE,
            columnNames = {"space_id", "type"}))
public class SpaceStatistic extends AbstractVersionedEntity<SpaceStatisticId>
    implements BaseEntity<SpaceStatisticId> {

  @EmbeddedId private @NotNull SpaceStatisticId spaceStatisticId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  @MapsId(SpaceStatisticId_.SPACE_ID)
  private @NotNull Space space;

  private @PositiveOrZero short value;

  protected SpaceStatistic() {}

  private SpaceStatistic(@Nonnull Space space, @Nonnull SpaceStatisticType type, short value) {
    this.space = Objects.requireNonNull(space);
    this.spaceStatisticId = new SpaceStatisticId(space.getId(), type);
    this.value = value;
  }

  public static @Nonnull SpaceStatistic ofInitial(
      @Nonnull Space space, @Nonnull SpaceStatisticType type) {
    return new SpaceStatistic(space, type, (short) 0);
  }

  public void increaseCount() {
    value = MathUtil.toShortExact(value + 1);
  }

  public @Nonnull Space getSpace() {
    return space;
  }

  public @Nonnull SpaceStatisticType getKey() {
    return spaceStatisticId.type;
  }

  public int getCount() {
    return value;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), spaceStatisticId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof SpaceStatistic that)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(spaceStatisticId, that.spaceStatisticId);
  }

  @Override
  public @Nullable SpaceStatisticId getId() {
    return spaceStatisticId;
  }

  @Override
  public @Nonnull SpaceStatisticId getIdNonNull() {
    if (spaceStatisticId == null) {
      throw new NoSuchElementException("Space statistic identifier not set");
    }
    return spaceStatisticId;
  }

  public enum SpaceStatisticLoadableField implements EntityLoadableField {
    SPACE
  }

  @Embeddable
  public record SpaceStatisticId(
      // the id is potentially null at creation, before Space is persisted
      @Column(name = "space_id", nullable = false, insertable = false, updatable = false) @Nullable
          Long spaceId,
      @Enumerated(EnumType.STRING)
          @Column(name = "type", nullable = false, insertable = false, updatable = false)
          SpaceStatisticType type) {}
}
