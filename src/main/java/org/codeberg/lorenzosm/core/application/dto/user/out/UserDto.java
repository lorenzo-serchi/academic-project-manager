/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.user.out;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.time.Instant;
import java.util.Objects;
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

  public static final String ID_KEY = "id";
  public static final String FIRST_NAME_KEY = "firstName";
  public static final String LAST_NAME_KEY = "lastName";
  public static final String EMAIL_KEY = "email";
  public static final String USERNAME_KEY = "username";
  public static final String SUMMARY_KEY = "summary";
  public static final String EMAIL_VERIFIED_KEY = "emailVerified";
  public static final String ROLES_KEY = "roles";
  public static final String CREATED_AT_KEY = "createdAt";
  public static final String ABOUT_KEY = "about";
  public static final String PROFILE_PICTURE_URL_KEY = "profilePictureUrl";
  public static final String CONTACT_EMAIL_KEY = "contactEmail";
  public static final String CONTACT_PHONE_NUMBER_KEY = "contactPhoneNumber";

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

  @Schema(description = "Summary information of the user.", readOnly = true)
  private final String summary;

  @Schema(description = "Verification status of the user's account email.", readOnly = true)
  private final @NotNull Boolean emailVerified;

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
    summary = builder.summary;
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

  @JsonProperty(ID_KEY)
  public @Nonnull String id() {
    return id;
  }

  @JsonProperty(FIRST_NAME_KEY)
  public @Nonnull String firstName() {
    return firstName;
  }

  @JsonProperty(LAST_NAME_KEY)
  public @Nonnull String lastName() {
    return lastName;
  }

  @JsonProperty(EMAIL_KEY)
  public @Nonnull String email() {
    return email;
  }

  @JsonProperty(USERNAME_KEY)
  public @Nonnull String username() {
    return username;
  }

  @JsonProperty(SUMMARY_KEY)
  public @Nullable String summary() {
    return summary;
  }

  @JsonProperty(EMAIL_VERIFIED_KEY)
  public @NotNull Boolean emailVerified() {
    return emailVerified;
  }

  @JsonProperty(ROLES_KEY)
  public @Nonnull Set<RoleDto> roles() {
    return roles;
  }

  @JsonProperty(CREATED_AT_KEY)
  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  @JsonProperty(ABOUT_KEY)
  public @Nullable String about() {
    return about;
  }

  @JsonProperty(PROFILE_PICTURE_URL_KEY)
  public @Nullable URI profilePictureUrl() {
    return profilePictureUrl;
  }

  @JsonProperty(CONTACT_EMAIL_KEY)
  public @Nullable String contactEmail() {
    return contactEmail;
  }

  @JsonProperty(CONTACT_PHONE_NUMBER_KEY)
  public @Nullable String contactPhoneNumber() {
    return contactPhoneNumber;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof UserDto userDto)) return false;
    return Objects.equals(id, userDto.id)
        && Objects.equals(firstName, userDto.firstName)
        && Objects.equals(lastName, userDto.lastName)
        && Objects.equals(email, userDto.email)
        && Objects.equals(username, userDto.username)
        && Objects.equals(summary, userDto.summary)
        && Objects.equals(emailVerified, userDto.emailVerified)
        && Objects.equals(roles, userDto.roles)
        && Objects.equals(createdAt, userDto.createdAt)
        && Objects.equals(about, userDto.about)
        && Objects.equals(profilePictureUrl, userDto.profilePictureUrl)
        && Objects.equals(contactEmail, userDto.contactEmail)
        && Objects.equals(contactPhoneNumber, userDto.contactPhoneNumber);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id,
        firstName,
        lastName,
        email,
        username,
        summary,
        emailVerified,
        roles,
        createdAt,
        about,
        profilePictureUrl,
        contactEmail,
        contactPhoneNumber);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String firstName;
    private String lastName;
    private String email;
    private String username;
    private String summary;
    private boolean emailVerified;
    private Set<RoleDto> roles;
    private Instant createdAt;
    private String about;
    private URI profilePictureUrl;
    private String contactEmail;
    private String contactPhoneNumber;

    private Builder() {}

    @JsonProperty(ID_KEY)
    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    @JsonProperty(FIRST_NAME_KEY)
    public Builder firstName(@Nonnull String firstName) {
      this.firstName = firstName;
      return this;
    }

    @JsonProperty(LAST_NAME_KEY)
    public Builder lastName(@Nonnull String lastName) {
      this.lastName = lastName;
      return this;
    }

    @JsonProperty(EMAIL_KEY)
    public Builder email(@Nonnull String email) {
      this.email = email;
      return this;
    }

    @JsonProperty(USERNAME_KEY)
    public Builder username(@Nonnull String username) {
      this.username = username;
      return this;
    }

    @JsonProperty(SUMMARY_KEY)
    public Builder summary(@Nullable String summary) {
      this.summary = summary;
      return this;
    }

    @JsonProperty(EMAIL_VERIFIED_KEY)
    public Builder emailVerified(boolean emailVerified) {
      this.emailVerified = emailVerified;
      return this;
    }

    @JsonProperty(ROLES_KEY)
    public Builder roles(@Nonnull Set<RoleDto> roles) {
      this.roles = roles;
      return this;
    }

    @JsonProperty(CREATED_AT_KEY)
    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    @JsonProperty(ABOUT_KEY)
    public Builder about(@Nullable String about) {
      this.about = about;
      return this;
    }

    @JsonProperty(PROFILE_PICTURE_URL_KEY)
    public Builder profilePictureUrl(@Nullable URI profilePictureUrl) {
      this.profilePictureUrl = profilePictureUrl;
      return this;
    }

    @JsonProperty(CONTACT_EMAIL_KEY)
    public Builder contactEmail(@Nullable String contactEmail) {
      this.contactEmail = contactEmail;
      return this;
    }

    @JsonProperty(CONTACT_PHONE_NUMBER_KEY)
    public Builder contactPhoneNumber(@Nullable String phoneNumber) {
      this.contactPhoneNumber = phoneNumber;
      return this;
    }

    public UserDto build() {
      return new UserDto(this);
    }
  }
}
