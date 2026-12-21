/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NonNullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.NullableOptionalField;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.field.OptionalField;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.ApplicationDto;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Email;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Phone;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.PhoneNumber;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserAbout;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "User", description = "A registered user.")
@JsonDeserialize(builder = UserDto.Builder.class)
public class UserDto implements ApplicationDto {

  // non-optional fields
  public static final String ID_KEY = "id";
  public static final String FIRST_NAME_KEY = "firstName";
  public static final String LAST_NAME_KEY = "lastName";
  public static final String USERNAME_KEY = "username";
  public static final String CREATED_AT_KEY = "createdAt";
  // optional fields
  public static final String ROLES_KEY = "roles";
  public static final String EMAIL_KEY = "email";
  public static final String EMAIL_VERIFIED_KEY = "emailVerified";
  public static final String CONTACT_EMAIL_KEY = "contactEmail";
  public static final String CONTACT_PHONE_NUMBER_KEY = "contactPhoneNumber";
  public static final String ABOUT_KEY = "about";
  public static final String SUMMARY_KEY = "summary";
  public static final String PROFILE_PICTURE_URL_KEY = "profilePictureUrl";

  @Schema(description = "Identifier of the user.", readOnly = true)
  @JsonProperty(ID_KEY)
  private final @NotNull String id;

  @Schema(description = "First name of the user.", readOnly = true)
  @JsonProperty(FIRST_NAME_KEY)
  private final @NotNull String firstName;

  @Schema(description = "Last name of the user.", readOnly = true)
  @JsonProperty(LAST_NAME_KEY)
  private final @NotNull String lastName;

  @Schema(description = "Username of the user.", readOnly = true)
  @JsonProperty(USERNAME_KEY)
  private final @NotNull String username;

  @Schema(description = "Creation date of the user.", readOnly = true)
  @JsonProperty(CREATED_AT_KEY)
  private final @NotNull Instant createdAt;

  @Schema(
      description = "Roles of the user (optional field).",
      type = SchemaType.ARRAY,
      implementation = RoleDto.class,
      readOnly = true)
  @JsonProperty(ROLES_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<Set<RoleDto>> roles;

  @Schema(
      description = "Account email-address of the user (optional field).",
      implementation = String.class,
      readOnly = true)
  @JsonProperty(EMAIL_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<String> email;

  @Schema(
      description = "Verification status of the user's account email (optional field).",
      implementation = Boolean.class,
      readOnly = true)
  @JsonProperty(EMAIL_VERIFIED_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NonNullableOptionalField<Boolean> emailVerified;

  @Schema(
      description = "Contact email of the user (optional field).",
      implementation = String.class)
  @JsonProperty(CONTACT_EMAIL_KEY)
  @JsonInclude(Include.NON_NULL)
  @jakarta.validation.constraints.Email(message = "{user.dto.contact_email_address.invalid}")
  @Size(max = Email.MAX_EMAIL_LENGTH, message = "{user.dto.contact_email_address.too_long}")
  private final NullableOptionalField<String> contactEmail;

  @Schema(description = "Phone number of the user (optional field).", implementation = String.class)
  @JsonProperty(CONTACT_PHONE_NUMBER_KEY)
  @JsonInclude(Include.NON_NULL)
  @PhoneNumber(message = "{user.dto.contact_phone_number.invalid}")
  @Size(max = Phone.MAX_PHONE_NUMBER_LENGTH, message = "{user.dto.contact_phone_number.too_long}")
  private final NullableOptionalField<String> contactPhoneNumber;

  @Schema(
      description = "Short summary of the user (optional field).",
      implementation = String.class)
  @JsonProperty(ABOUT_KEY)
  @JsonInclude(Include.NON_NULL)
  @Size(max = UserAbout.MAX_LENGTH, message = "{user.dto.about.too_long}")
  private final NullableOptionalField<String> about;

  // TODO [api] allow changing user summary
  @Schema(
      description = "Summary information of the user (optional field).",
      implementation = String.class,
      readOnly = true)
  @JsonProperty(SUMMARY_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NullableOptionalField<String> summary;

  @Schema(
      description = "URL of the user's profile picture (optional field).",
      implementation = URI.class)
  @JsonProperty(PROFILE_PICTURE_URL_KEY)
  @JsonInclude(Include.NON_NULL)
  private final NullableOptionalField<URI> profilePictureUrl;

  @JsonIgnore private final UserCapabilities<DomainCapability> domainCapabilities;

  private UserDto(@Nonnull Builder builder) {
    id = builder.id;
    firstName = builder.firstName;
    lastName = builder.lastName;
    username = builder.username;
    createdAt = builder.createdAt;
    roles = builder.roles;
    email = builder.email;
    emailVerified = builder.emailVerified;
    contactEmail = builder.contactEmail;
    contactPhoneNumber = builder.contactPhoneNumber;
    about = builder.about;
    summary = builder.summary;
    profilePictureUrl = builder.profilePictureUrl;
    domainCapabilities = builder.domainCapabilities;
  }

  public static @Nonnull Builder newBuilder() {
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

  public @Nonnull String username() {
    return username;
  }

  public @Nonnull Instant createdAt() {
    return createdAt;
  }

  public @Nullable NonNullableOptionalField<Set<RoleDto>> roles() {
    return roles;
  }

  public @Nullable NonNullableOptionalField<String> email() {
    return email;
  }

  public @Nullable NonNullableOptionalField<Boolean> emailVerified() {
    return emailVerified;
  }

  public @Nullable NullableOptionalField<String> contactEmail() {
    return contactEmail;
  }

  public @Nullable NullableOptionalField<String> contactPhoneNumber() {
    return contactPhoneNumber;
  }

  public @Nullable NullableOptionalField<String> about() {
    return about;
  }

  public @Nullable NullableOptionalField<String> summary() {
    return summary;
  }

  public @Nullable NullableOptionalField<URI> profilePictureUrl() {
    return profilePictureUrl;
  }

  public @Nullable UserCapabilities<DomainCapability> domainCapabilities() {
    return domainCapabilities;
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String firstName;
    private String lastName;
    private String username;
    private Instant createdAt;
    private NonNullableOptionalField<Set<RoleDto>> roles;
    private NonNullableOptionalField<String> email;
    private NonNullableOptionalField<Boolean> emailVerified;
    private NullableOptionalField<String> contactEmail;
    private NullableOptionalField<String> contactPhoneNumber;
    private NullableOptionalField<String> about;
    private NullableOptionalField<String> summary;
    private NullableOptionalField<URI> profilePictureUrl;
    private UserCapabilities<DomainCapability> domainCapabilities;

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

    @JsonProperty(USERNAME_KEY)
    public Builder username(@Nonnull String username) {
      this.username = username;
      return this;
    }

    @JsonProperty(CREATED_AT_KEY)
    public Builder createdAt(@Nonnull Instant createdAt) {
      this.createdAt = createdAt;
      return this;
    }

    @JsonProperty(ROLES_KEY)
    public Builder roles(@Nonnull Set<RoleDto> roles) {
      this.roles = OptionalField.of(roles);
      return this;
    }

    @JsonProperty(EMAIL_KEY)
    public Builder email(@Nonnull String email) {
      this.email = OptionalField.of(email);
      return this;
    }

    @JsonProperty(EMAIL_VERIFIED_KEY)
    public Builder emailVerified(boolean emailVerified) {
      this.emailVerified = OptionalField.of(emailVerified);
      return this;
    }

    @JsonProperty(CONTACT_EMAIL_KEY)
    public Builder contactEmail(@Nullable String contactEmail) {
      this.contactEmail = OptionalField.ofNullable(contactEmail);
      return this;
    }

    @JsonProperty(CONTACT_PHONE_NUMBER_KEY)
    public Builder contactPhoneNumber(@Nullable String phoneNumber) {
      this.contactPhoneNumber = OptionalField.ofNullable(phoneNumber);
      return this;
    }

    public Builder about(@Nullable String about) {
      this.about = OptionalField.ofNullable(about);
      return this;
    }

    @JsonProperty(SUMMARY_KEY)
    public Builder summary(@Nullable String summary) {
      this.summary = OptionalField.ofNullable(summary);
      return this;
    }

    @JsonProperty(PROFILE_PICTURE_URL_KEY)
    public Builder profilePictureUrl(@Nullable URI profilePictureUrl) {
      this.profilePictureUrl = OptionalField.ofNullable(profilePictureUrl);
      return this;
    }

    @JsonIgnore
    public Builder domainCapabilities(
        @Nullable UserCapabilities<DomainCapability> domainCapabilities) {
      this.domainCapabilities = domainCapabilities;
      return this;
    }

    public @Nonnull UserDto build() {
      return new UserDto(this);
    }
  }
}
