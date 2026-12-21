/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.serde.serializers;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import java.io.IOException;

// only using Enum#name()
@SuppressWarnings("rawtypes")
public class LowercaseEnumSerializer extends StdSerializer<Enum> {

  public LowercaseEnumSerializer() {
    super(Enum.class);
  }

  @Override
  public void serialize(Enum value, JsonGenerator gen, SerializerProvider provider)
      throws IOException {
    if (value == null) {
      gen.writeNull();
    } else {
      gen.writeString(value.name().toLowerCase());
    }
  }
}
