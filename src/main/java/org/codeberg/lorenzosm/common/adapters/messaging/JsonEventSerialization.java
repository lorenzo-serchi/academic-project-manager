/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.Nonnull;

// FIXME: temporary hack to serialize events to json from the event classes themselves.
// need to write a test to check whether the managed bean is able to deserialize what
// this one produces
public final class JsonEventSerialization {

  private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

  static {
    OBJECT_MAPPER.registerModule(new JavaTimeModule());
  }

  private JsonEventSerialization() {}

  public static JsonNode toJson(@Nonnull Object payload) {
    return OBJECT_MAPPER.valueToTree(payload);
  }
}
