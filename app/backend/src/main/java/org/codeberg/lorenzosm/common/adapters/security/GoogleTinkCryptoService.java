/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.security;

import com.google.crypto.tink.Aead;
import com.google.crypto.tink.KeysetHandle;
import com.google.crypto.tink.RegistryConfiguration;
import com.google.crypto.tink.aead.AeadConfig;
import com.google.crypto.tink.aead.AeadParameters;
import com.google.crypto.tink.aead.AesGcmParameters;
import io.quarkus.runtime.Startup;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import java.security.GeneralSecurityException;
import org.codeberg.lorenzosm.common.util.CryptoService;

// FIXME: [portability] this uses a Quarkus specific annotation (@Startup)
//  (see: https://quarkus.io/guides/cdi-reference#startup_event)

@Startup
@ApplicationScoped
public class GoogleTinkCryptoService implements CryptoService {

  private final Aead aead;

  // FIXME [security] this uses an in-memory keyset. Proper key management (KMS) should be done
  // in production.
  // see: https://developers.google.com/tink/key-management-overview
  public GoogleTinkCryptoService() {
    try {
      AeadConfig.register();
      // FIXME [security] not much thought went into choosing these values beyond what I could find
      // in terms of "best practices"
      final AeadParameters aesGsmParameters =
          AesGcmParameters.builder()
              .setIvSizeBytes(12)
              .setKeySizeBytes(16)
              .setTagSizeBytes(16)
              .build();
      final KeysetHandle keysetHandle = KeysetHandle.generateNew(aesGsmParameters);
      aead = keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead.class);
    } catch (GeneralSecurityException e) {
      throw new IllegalStateException(e);
    }
  }

  @Override
  public @Nonnull byte[] encrypt(@Nonnull byte[] plainText) {
    try {
      return aead.encrypt(plainText, null);
    } catch (GeneralSecurityException e) {
      throw new IllegalArgumentException(e);
    }
  }

  @Override
  public @Nonnull byte[] decrypt(@Nonnull byte[] cipherText) {
    try {
      return aead.decrypt(cipherText, null);
    } catch (GeneralSecurityException e) {
      throw new IllegalArgumentException(e);
    }
  }
}
