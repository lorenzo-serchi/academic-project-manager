/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatchException;
import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BadRequestException;

@Dependent
public class JsonPatchUtil {

  private final ObjectMapper objectMapper;

  @Inject
  public JsonPatchUtil(@Nonnull ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  public <D> @Valid D mergePatchDto(
      @Nonnull D dto, @Nonnull JsonMergePatch jsonMergePatch, @Nonnull Class<D> dtoClass) {
    try {
      final JsonNode dtoJson = objectMapper.valueToTree(dto);
      final JsonNode updatedDtoJson = jsonMergePatch.apply(dtoJson);
      return objectMapper.convertValue(updatedDtoJson, dtoClass);
    } catch (JsonPatchException | IllegalArgumentException e) {
      throw new BadRequestException();
    }
  }
}
