/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.messaging.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.Nonnull;
import java.util.Objects;

// TODO [test] temporary hack to serialize events to JSON from the event classes themselves.
// need to write a test to check whether the managed bean is able to deserialize what
// this one produces
public final class JsonEventSerialization {

  private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

  static {
    OBJECT_MAPPER.registerModule(new JavaTimeModule());
  }

  private JsonEventSerialization() {
    // This utility class should not be instantiated
  }

  public static JsonNode toJson(@Nonnull Object payload) {
    Objects.requireNonNull(payload);
    return OBJECT_MAPPER.valueToTree(payload);
  }
}
