/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Function;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.EntityIdExt;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.InvalidEntityIdException;

@ApplicationScoped
public class IdMapper {

  public <I extends EntityIdExt> @Nullable I toDomainOrNull(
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
   * Converts id in string form to the given id type, throwing a client supplied exception on
   * invalid ones (the invalid id is passed to the supplier).
   */
  public <I extends EntityIdExt> @Nonnull I toDomainThrowingOnInvalid(
      @Nonnull String idDto,
      @Nonnull Function<String, I> idMapper,
      @Nonnull Function<String, RuntimeException> exceptionProducer) {
    final I id;
    try {
      id = idMapper.apply(idDto);
    } catch (InvalidEntityIdException e) {
      throw exceptionProducer.apply(idDto);
    }
    return id;
  }

  /**
   * Converts ids in string form to the given id type, throwing a client supplied exception on
   * invalid ones (the invalid id is passed to the supplier).
   */
  public <I extends EntityIdExt> @Nonnull Set<I> toDomainThrowingOnInvalid(
      @Nonnull Set<String> idDtos,
      @Nonnull Function<String, I> idMapper,
      @Nonnull Function<String, RuntimeException> exceptionProducer) {
    final Set<I> ids = new HashSet<>();
    for (String idDto : idDtos) {
      final I id;
      try {
        id = idMapper.apply(idDto);
        ids.add(id);
      } catch (InvalidEntityIdException ignored) {
        throw exceptionProducer.apply(idDto);
      }
    }
    return ids;
  }

  /** Converts ids in string form to the given id type, skipping invalid ones. */
  public <I extends EntityIdExt> @Nonnull Set<I> toDomainSkippingInvalid(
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
