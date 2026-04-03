/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.inbox.out;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(name = "Inbox", description = "Represents information about a user's inbox.")
public class InboxDto {

  @Schema(description = "Identifier of the inbox.", readOnly = true)
  private final @NotNull String id;

  @Schema(description = "Rules that determine which updates the inbox accepts.", readOnly = true)
  private final @NotNull UpdatePreferencesDto updatePreferences;

  @Schema(
      description = "Total number of updates yet to be marked as seen in the inbox.",
      readOnly = true)
  private final @NotNull Integer unseenUpdatesCount;

  private InboxDto(Builder builder) {
    id = builder.id;
    updatePreferences = builder.updatePreferences;
    unseenUpdatesCount = builder.unseenUpdatesCount;
  }

  public static Builder newBuilder() {
    return new Builder();
  }

  public @Nonnull String getId() {
    return id;
  }

  public @Nonnull UpdatePreferencesDto getUpdatePreferences() {
    return updatePreferences;
  }

  public @Nonnull Integer getUnseenUpdatesCount() {
    return unseenUpdatesCount;
  }

  public static final class Builder {

    private String id;
    private UpdatePreferencesDto updatePreferences;
    private Integer unseenUpdatesCount;

    private Builder() {}

    public Builder id(@Nonnull String id) {
      this.id = id;
      return this;
    }

    public Builder updatePreferences(@Nonnull UpdatePreferencesDto updatePreferences) {
      this.updatePreferences = updatePreferences;
      return this;
    }

    public Builder unseenUpdatesCount(@Nonnull Integer unseenUpdatesCount) {
      this.unseenUpdatesCount = unseenUpdatesCount;
      return this;
    }

    public InboxDto build() {
      return new InboxDto(this);
    }
  }
}
