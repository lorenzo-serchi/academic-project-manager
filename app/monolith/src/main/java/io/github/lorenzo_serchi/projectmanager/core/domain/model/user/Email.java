/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.user;

import jakarta.annotation.Nonnull;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Objects;

@Embeddable
public class Email {

  public static final int MAX_EMAIL_LENGTH = 255;

  @NotNull
  @jakarta.validation.constraints.Email
  @Size(max = MAX_EMAIL_LENGTH)
  @Column(name = "contact_email", length = MAX_EMAIL_LENGTH)
  private String emailAddress;

  protected Email() {}

  private Email(@Nonnull String emailAddress) {
    this.emailAddress = Objects.requireNonNull(emailAddress);
  }

  public static @Nonnull Email of(@Nonnull String emailAddress) {
    return new Email(emailAddress);
  }

  public @Nonnull String getEmailAddress() {
    return emailAddress;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(emailAddress);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Email email)) return false;
    return Objects.equals(emailAddress, email.emailAddress);
  }

  @Override
  public String toString() {
    return emailAddress;
  }
}
