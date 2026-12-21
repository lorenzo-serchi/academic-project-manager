/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resource;

import jakarta.annotation.Nonnull;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public enum FolderType {
  ROOT,
  HOME,
  TRASH,
  ARCHIVE,
  USER_CREATED;

  private static final Set<FolderType> USER_CREATED_STATES = Set.of(USER_CREATED);
  private static final Set<FolderType> NOT_USER_CREATED_STATES = negate(USER_CREATED_STATES);

  private static @Nonnull Set<FolderType> negate(@Nonnull Set<FolderType> states) {
    return Arrays.stream(values()).filter(s -> !states.contains(s)).collect(Collectors.toSet());
  }

  public boolean isRoot() {
    return this == ROOT;
  }

  public boolean isHome() {
    return this == HOME;
  }

  public boolean isTrash() {
    return this == TRASH;
  }

  public boolean isArchive() {
    return this == ARCHIVE;
  }

  public boolean isUserCreated() {
    return USER_CREATED_STATES.contains(this);
  }

  public boolean isNotUserCreated() {
    return NOT_USER_CREATED_STATES.contains(this);
  }
}
