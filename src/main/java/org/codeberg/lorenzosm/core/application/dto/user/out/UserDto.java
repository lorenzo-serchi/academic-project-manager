/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.user.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.codeberg.lorenzosm.core.domain.model.user.Email;
import org.codeberg.lorenzosm.core.domain.model.user.Phone;
import org.codeberg.lorenzosm.core.domain.model.user.PhoneNumber;
import org.codeberg.lorenzosm.core.domain.model.user.UserAbout;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "User", description = "A registered user.")
@JsonDeserialize(builder = UserDto.Builder.class)
public class UserDto implements ApplicationDto {

  @Schema(description = "Identifier of the user.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "First name of the user.", readOnly = true)
  private final @NotNull String firstName;

  @Schema(description = "Last name of the user.", readOnly = true)
  private final @NotNull String lastName;

  @Schema(description = "Account email-address of the user.", readOnly = true)
  private final @NotNull String email;

  @Schema(description = "Username of the user.", readOnly = true)
  private final @NotNull String username;

  @Schema(description = "Verification status of the user's account email.", readOnly = true)
  private final boolean emailVerified;

  @Schema(description = "Roles of the user.", readOnly = true)
  @NotEmpty(message = "{user.dto.roles.empty}")
  private final Set<RoleDto> roles;

  @Schema(description = "Creation date of the user.", readOnly = true)
  private final @NotNull Instant createdAt;

  @Schema(description = "Short summary of the user.")
  @Size(max = UserAbout.MAX_TEXT_LENGTH, message = "{user.dto.about.too_long}")
  private final String about;

  @Schema(description = "URL of the user's profile picture.")
  private final URI profilePictureUrl;

  @Schema(description = "Contact email of the user.")
  @jakarta.validation.constraints.Email(message = "{user.dto.contact_email_address.invalid}")
  @Size(max = Email.MAX_EMAIL_LENGTH, message = "{user.dto.contact_email_address.too_long}")
  private final String contactEmail;

  @Schema(description = "Phone number of the user.")
  @PhoneNumber(message = "{user.dto.contact_phone_number.invalid}")
  @Size(max = Phone.MAX_PHONE_NUMBER_LENGTH, message = "{user.dto.contact_phone_number.too_long}")
  private final String contactPhoneNumber;

  private UserDto(Builder builder) {
    id = builder.id;
    firstName = builder.firstName;
    lastName = builder.lastName;
    email = builder.email;
    username = builder.username;
    emailVerified = builder.emailVerified;
    roles = builder.roles;
    createdAt = builder.createdAt;
    about = builder.about;
    profilePictureUrl = builder.profilePictureUrl;
    contactEmail = builder.contactEmail;
    contactPhoneNumber = builder.contactPhoneNumber;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String id() {
    return id;
  }

  public @Nonnull String firstName() {
    return firstName;
  }

  public @Nonnull String lastName() {
    return lastName;
  }

  public @Nonnull String email() {
    return email;
  }

  public @Nonnull String username() {
    return username;
  }

  public boolean emailVerified() {
    return emailVerified;
  }

  public @Nonnull Set<RoleDto> roles() {
    return roles;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public @Nullable String about() {
    return about;
  }

  public @Nullable URI profilePictureUrl() {
    return profilePictureUrl;
  }

  public @Nullable String contactEmail() {
    return contactEmail;
  }

  public @Nullable String contactPhoneNumber() {
    return contactPhoneNumber;
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String username;
    private boolean emailVerified;
    private Set<RoleDto> roles;
    private Instant createdAt;
    private String about;
    private URI profilePictureUrl;
    private String contactEmail;
    private String contactPhoneNumber;

    private Builder() {
    }

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder firstName(@Nonnull String firstName) {
      this.firstName = firstName;
      return this;
    }

    public Builder lastName(@Nonnull String lastName) {
      this.lastName = lastName;
      return this;
    }

    public Builder email(@Nonnull String email) {
      this.email = email;
      return this;
    }

    public Builder username(@Nonnull String username) {
      this.username = username;
      return this;
    }

    public Builder emailVerified(boolean emailVerified) {
      this.emailVerified = emailVerified;
      return this;
    }

    public Builder roles(@Nonnull Set<RoleDto> roles) {
      this.roles = roles;
      return this;
    }

    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    public Builder about(@Nullable String about) {
      this.about = about;
      return this;
    }

    public Builder profilePictureUrl(@Nullable URI profilePictureUrl) {
      this.profilePictureUrl = profilePictureUrl;
      return this;
    }

    public Builder contactEmail(@Nullable String contactEmail) {
      this.contactEmail = contactEmail;
      return this;
    }

    public Builder contactPhoneNumber(@Nullable String phoneNumber) {
      this.contactPhoneNumber = phoneNumber;
      return this;
    }

    public UserDto build() {
      return new UserDto(this);
    }
  }
}
