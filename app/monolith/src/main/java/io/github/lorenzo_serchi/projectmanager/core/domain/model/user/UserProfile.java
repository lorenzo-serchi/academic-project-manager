/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.user;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;
import java.util.Objects;
import java.util.StringJoiner;
import org.hibernate.annotations.Formula;

@Embeddable
public class UserProfile {

  @Embedded private UserSummary summary;

  @Embedded private UserAbout about;

  @Embedded private Picture profilePicture;

  @Embedded private Phone contactPhone;

  @Embedded private Email contactEmail;

  // to ensure embeddables with fields all set to null are not null themselves
  // see: https://stackoverflow.com/q/40979957
  @Formula("0")
  private byte dummy;

  protected UserProfile() {}

  public static @Nonnull UserProfile emptyProfile() {
    return new UserProfile();
  }

  public void changeSummary(@Nullable UserSummary userSummary) {
    this.summary = userSummary;
  }

  public void changeAbout(@Nullable UserAbout userAbout) {
    this.about = userAbout;
  }

  public void changeProfilePicture(@Nullable Picture profilePicture) {
    this.profilePicture = profilePicture;
  }

  public void changeContactPhone(@Nullable Phone contactPhone) {
    this.contactPhone = contactPhone;
  }

  public void changeContactEmail(@Nullable Email email) {
    this.contactEmail = email;
  }

  public @Nullable UserSummary getSummary() {
    return summary;
  }

  public @Nullable UserAbout getAbout() {
    return about;
  }

  public @Nullable Picture getProfilePicture() {
    return profilePicture;
  }

  public @Nullable Phone getContactPhone() {
    return contactPhone;
  }

  public @Nullable Email getContactEmail() {
    return contactEmail;
  }

  @Override
  public int hashCode() {
    return Objects.hash(summary, about, profilePicture, contactPhone, contactEmail);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof UserProfile that)) return false;
    return Objects.equals(summary, that.summary)
        && Objects.equals(about, that.about)
        && Objects.equals(profilePicture, that.profilePicture)
        && Objects.equals(contactPhone, that.contactPhone)
        && Objects.equals(contactEmail, that.contactEmail);
  }

  @Override
  public String toString() {
    return new StringJoiner(",")
        .add("summary=" + summary)
        .add("about=" + about)
        .add("profilePicture=" + profilePicture)
        .add("contactPhone=" + contactPhone)
        .add("contactEmail=" + contactEmail)
        .add("dummy=" + dummy)
        .toString();
  }
}
