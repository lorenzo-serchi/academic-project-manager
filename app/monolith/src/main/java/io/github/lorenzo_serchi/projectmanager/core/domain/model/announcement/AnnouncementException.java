/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public class AnnouncementException extends DomainException {

  private AnnouncementException(
      @Nonnull AnnouncementError announcementError, Serializable... args) {
    super(announcementError, args);
  }

  public static @Nonnull AnnouncementException ofNotFound(
      @Nonnull AnnouncementIdExt announcementId) {
    return new AnnouncementException(AnnouncementError.NOT_FOUND, announcementId.toString());
  }

  public static @Nonnull AnnouncementException ofNotFound(@Nonnull String announcementIdString) {
    return new AnnouncementException(AnnouncementError.NOT_FOUND, announcementIdString);
  }

  public static @Nonnull AnnouncementException ofAlreadyTombstoned() {
    return new AnnouncementException(AnnouncementError.ALREADY_TOMBSTONED);
  }

  /** Errors that may occur in the context of an announcement. */
  public enum AnnouncementError implements DomainError {
    /** The announcement could not be found. */
    NOT_FOUND("announcement.not_found"),

    /** The announcement is already tombstoned. */
    ALREADY_TOMBSTONED("announcement.already_tombstoned");

    private final String errorId;

    AnnouncementError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
