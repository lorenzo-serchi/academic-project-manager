/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.ws.rs.WebApplicationException;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.Capability;

/** Represents whether a user is authorized to perform an action within the Domain */
public class AuthzCapability extends Capability<WebApplicationException> {

  protected AuthzCapability(boolean value, @Nullable WebApplicationException denialReason) {
    super(value, denialReason != null ? Set.of(denialReason) : null);
  }

  public static @Nonnull AuthzCapability ofGranted() {
    return new AuthzCapability(true, null);
  }

  public static @Nonnull AuthzCapability ofDenied() {
    return new AuthzCapability(false, null);
  }

  public static @Nonnull AuthzCapability fromAuthzException(
      @Nonnull WebApplicationException authzException) {
    return new AuthzCapability(false, authzException);
  }

  public static @Nonnull AuthzCapability fromAuthzAssertion(@Nonnull Runnable assertion) {
    try {
      assertion.run();
    } catch (WebApplicationException authzException) {
      return AuthzCapability.fromAuthzException(authzException);
    }
    return AuthzCapability.ofGranted();
  }
}
