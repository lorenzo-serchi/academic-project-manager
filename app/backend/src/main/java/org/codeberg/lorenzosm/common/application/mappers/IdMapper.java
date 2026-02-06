/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.Dependent;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;
import org.codeberg.lorenzosm.common.domain.model.EntityId;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.InvalidEntityIdException;

@Dependent
public class IdMapper {

  public <I extends EntityId> @Nullable I toDomainOrNull(
      @Nonnull String idDto, @Nonnull Function<String, I> idMapper) {
    final I id;
    try {
      id = idMapper.apply(idDto);
    } catch (InvalidEntityIdException e) {
      return null;
    }
    return id;
  }

  /**
   * Converts id in string form to the given id type, throwing a not found exception on invalid
   * ones.
   */
  public <I extends EntityId> @Nonnull I toDomainThrowingOnInvalid(
      @Nonnull String idDto,
      @Nonnull Function<String, I> idMapper,
      @Nonnull Function<String, EntityNotFoundException> notFoundProducer) {
    final I id;
    try {
      id = idMapper.apply(idDto);
    } catch (InvalidEntityIdException e) {
      throw notFoundProducer.apply(idDto);
    }
    return id;
  }

  /**
   * Converts ids in string form to the given id type, throwing a not found exception on invalid
   * ones.
   */
  public <I extends EntityId> @Nonnull Set<I> toDomainThrowingOnInvalid(
      @Nonnull Set<String> idDtos,
      @Nonnull Function<String, I> idMapper,
      @Nonnull Function<String, EntityNotFoundException> notFoundProducer) {
    final Set<I> ids = new HashSet<>();
    for (String idDto : idDtos) {
      final I id;
      try {
        id = idMapper.apply(idDto);
        ids.add(id);
      } catch (InvalidEntityIdException ignored) {
        notFoundProducer.apply(idDto);
      }
    }
    return ids;
  }

  /** Converts ids in string form to the given id type, skipping invalid ones. */
  public <I extends EntityId> @Nonnull Set<I> toDomainSkippingInvalid(
      @Nonnull Set<String> idDtos, @Nonnull Function<String, I> idMapper) {
    final Set<I> ids = new HashSet<>();
    for (String idDto : idDtos) {
      final I id;
      try {
        id = idMapper.apply(idDto);
        ids.add(id);
      } catch (InvalidEntityIdException ignored) {
        // skips invalid id
      }
    }
    return ids;
  }
}
