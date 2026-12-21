/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.util;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.function.Function;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.AbstractDomainEventDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.dto.DomainEventDto;
import io.github.lorenzo_serchi.projectmanager.common.application.mappers.IdMapper;

@ApplicationScoped
public class EventMapperUtils {

  protected final IdMapper idMapper;

  @Inject
  public EventMapperUtils(@Nonnull IdMapper idMapper) {
    this.idMapper = idMapper;
  }

  public final <F1, F2> @Nonnull F2 deserializeField(
      @Nonnull F1 field,
      @Nonnull Function<F1, F2> deserializer,
      @Nonnull String fieldName,
      @Nonnull DomainEventDto eventDto) {
    try {
      return deserializer.apply(field);
    } catch (Exception e) {
      throw EventDeserializationException.ofInvalidFieldValue(fieldName, eventDto.id(), e);
    }
  }

  public <I> @Nonnull I deserializeAggregateId(
      @Nonnull String aggregateId,
      @Nonnull Function<String, I> idMapper,
      @Nonnull DomainEventDto eventDto) {
    try {
      return idMapper.apply(aggregateId);
    } catch (Exception e) {
      throw EventDeserializationException.ofInvalidFieldValue(
          AbstractDomainEventDto.AGGREGATE_ID_KEY, eventDto.id(), e);
    }
  }
}
