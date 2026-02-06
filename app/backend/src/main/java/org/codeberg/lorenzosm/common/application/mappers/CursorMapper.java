/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.mappers;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import java.nio.ByteBuffer;
import java.util.Base64;
import org.codeberg.lorenzosm.common.util.pagination.Cursor;

@Dependent
public class CursorMapper {

  public String toBase64UrlString(Cursor cursor) {
    final long cursorLong = cursor.key();
    final byte[] valueByteArray = ByteBuffer.allocate(Long.BYTES).putLong(cursorLong).array();
    return Base64.getUrlEncoder().encodeToString(valueByteArray);
  }

  public Cursor fromBase64UrlString(@Nonnull String valueBase64UrlEncoded) {
    final byte[] valueByteArray = Base64.getUrlDecoder().decode(valueBase64UrlEncoded);
    final long cursorLong = ByteBuffer.wrap(valueByteArray).getLong();
    return new Cursor(cursorLong);
  }
}
