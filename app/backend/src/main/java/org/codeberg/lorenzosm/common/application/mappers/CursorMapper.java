/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.application.mappers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;
import org.codeberg.lorenzosm.common.util.CryptoService;
import org.codeberg.lorenzosm.common.util.pagination.BaseCursor;

@Dependent
public class CursorMapper<E extends AbstractBaseEntity, C extends BaseCursor<E>> {

  private final ObjectMapper objectMapper;
  private final CryptoService cryptoService;

  @Inject
  public CursorMapper(@Nonnull ObjectMapper objectMapper, @Nonnull CryptoService cryptoService) {
    this.objectMapper = objectMapper;
    this.cryptoService = cryptoService;
  }

  public @Nonnull String toBase64UrlString(@Nonnull BaseCursor<?> cursor) {
    final String cursorString = objectMapper.valueToTree(cursor).toString();
    final byte[] cursorByteArray = cursorString.getBytes(StandardCharsets.UTF_8);
    final byte[] encryptedCursorBytes = cryptoService.encrypt(cursorByteArray);
    return Base64.getUrlEncoder().encodeToString(encryptedCursorBytes);
  }

  public @Nonnull C fromBase64UrlString(
      @Nonnull String valueBase64UrlEncoded, @Nonnull Class<C> cursorClazz)
      throws JsonProcessingException {
    final byte[] valueByteArray = Base64.getUrlDecoder().decode(valueBase64UrlEncoded);
    final byte[] decryptedValueBytes = cryptoService.decrypt(valueByteArray);
    final String valueString = new String(decryptedValueBytes, StandardCharsets.UTF_8);
    return objectMapper.readValue(valueString, cursorClazz);
  }
}
