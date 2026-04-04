/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.mappers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.common.application.exceptions.ApplicationException;
import org.codeberg.lorenzosm.core.application.dto.update.out.payloads.UpdatePayloadDto;

@Dependent
public class UpdatePayloadMapper {

  private final ObjectMapper objectMapper;

  UpdatePayloadMapper(@Nonnull ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  // FIXME: if you can make an interface work (instead of a String), there is less risk of mistakes
  public @Nonnull String toDomain(@Nonnull UpdatePayloadDto payload) {
    return objectMapper.valueToTree(payload).toString();
  }

  public @Nonnull UpdatePayloadDto toDto(@Nonnull String payload) {
    try {
      return objectMapper.readValue(payload, UpdatePayloadDto.class);
    } catch (JsonProcessingException e) {
      throw ApplicationException.ofGeneric(e);
    }
  }
}
