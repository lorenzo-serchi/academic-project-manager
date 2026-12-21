/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.application.mappers;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.cbor.CBORFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.module.paramnames.ParameterNamesModule;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import java.io.IOException;
import java.util.Base64;
import io.github.lorenzo_serchi.projectmanager.common.application.util.BaseCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.util.CryptoService;

@Dependent
public class CursorMapper {

  private static final ObjectMapper CBOR_MAPPER;

  static {
    // to minimize payload size, CBOR (see: https://www.rfc-editor.org/rfc/rfc8949.html) is used
    // (Jackson provides it through the ObjectMapper API)
    CBOR_MAPPER = new ObjectMapper(new CBORFactory());
    CBOR_MAPPER.registerModule(new JavaTimeModule());
    CBOR_MAPPER.enable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    CBOR_MAPPER.setDefaultPropertyInclusion(Include.NON_NULL);
    CBOR_MAPPER.registerModule(new ParameterNamesModule(JsonCreator.Mode.PROPERTIES));
  }

  private final CryptoService cryptoService;

  @Inject
  public CursorMapper(@Nonnull CryptoService cryptoService) {
    this.cryptoService = cryptoService;
  }

  public <C extends BaseCursor<?>> @Nonnull String toDto(@Nonnull C cursor) {
    final byte[] cursorByteArray;
    try {
      cursorByteArray = CBOR_MAPPER.writeValueAsBytes(cursor);
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    }
    final byte[] encryptedCursorBytes = cryptoService.encrypt(cursorByteArray);
    return Base64.getUrlEncoder().encodeToString(encryptedCursorBytes);
  }

  public <C extends BaseCursor<?>> @Nonnull C toDomain(
      @Nonnull String valueBase64UrlEncoded, @Nonnull Class<C> cursorClazz)
      throws JsonProcessingException {
    final byte[] valueByteArray = Base64.getUrlDecoder().decode(valueBase64UrlEncoded);
    final byte[] decryptedValueBytes = cryptoService.decrypt(valueByteArray);
    try {
      return CBOR_MAPPER.readValue(decryptedValueBytes, cursorClazz);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }
}
