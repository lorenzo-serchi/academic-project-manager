/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.user;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class Phone {

  public static final int MAX_PHONE_NUMBER_LENGTH = 25;

  @NotNull
  @PhoneNumber
  @Size(max = MAX_PHONE_NUMBER_LENGTH)
  @Column(name = "contact_phone_number", length = MAX_PHONE_NUMBER_LENGTH)
  private String phoneNumber;

  protected Phone() {}

  private Phone(@Nonnull String phoneNumber) {
    this.phoneNumber = Objects.requireNonNull(phoneNumber);
  }

  public static Phone of(@Nonnull String phoneNumber) {
    return new Phone(phoneNumber);
  }

  public @Nonnull String getPhoneNumber() {
    return phoneNumber;
  }
}
