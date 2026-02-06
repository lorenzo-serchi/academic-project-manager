/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.user.out;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.util.Objects;
import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "UserSummary", description = "Essential information of a user (read-only).")
@JsonDeserialize(builder = UserSummaryDto.Builder.class)
public class UserSummaryDto implements ApplicationDto {

  @Schema(description = "Identifier of the user.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "First name of the user.", readOnly = true)
  private final @NotNull String firstName;

  @Schema(description = "Last name of the user.", readOnly = true)
  private final @NotNull String lastName;

  @Schema(description = "Username of the user.", readOnly = true)
  private final @NotNull String username;

  @Schema(description = "Summary information of the user.", readOnly = true)
  private final String summary;

  @Schema(description = "URL of the user's profile picture.", readOnly = true)
  private final URI profilePictureUrl;

  @Schema(description = "Contact email of the user.", readOnly = true)
  private final String contactEmail;

  private UserSummaryDto(Builder builder) {
    id = builder.id;
    firstName = builder.firstName;
    lastName = builder.lastName;
    username = builder.username;
    summary = builder.summary;
    profilePictureUrl = builder.profilePictureUrl;
    contactEmail = builder.contactEmail;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull String getFirstName() {
    return firstName;
  }

  public @Nonnull String getLastName() {
    return lastName;
  }

  public @Nonnull String getUsername() {
    return username;
  }

  public @Nullable String getSummary() {
    return summary;
  }

  public @Nullable URI getProfilePictureUrl() {
    return profilePictureUrl;
  }

  public @Nullable String getContactEmail() {
    return contactEmail;
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof UserSummaryDto that)) {
      return false;
    }
    return Objects.equals(id, that.id)
        && Objects.equals(firstName, that.firstName)
        && Objects.equals(lastName, that.lastName)
        && Objects.equals(username, that.username)
        && Objects.equals(summary, that.summary)
        && Objects.equals(profilePictureUrl, that.profilePictureUrl)
        && Objects.equals(contactEmail, that.contactEmail);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        id, firstName, lastName, username, summary, profilePictureUrl, contactEmail);
  }

  @JsonPOJOBuilder(withPrefix = "")
  public static final class Builder {

    private String id;
    private String firstName;
    private String lastName;
    private String username;
    private String summary;
    private URI profilePictureUrl;
    private String contactEmail;

    private Builder() {}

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

    public Builder username(@Nonnull String username) {
      this.username = username;
      return this;
    }

    public Builder summary(@Nullable String summary) {
      this.summary = summary;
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

    public UserSummaryDto build() {
      return new UserSummaryDto(this);
    }
  }
}
