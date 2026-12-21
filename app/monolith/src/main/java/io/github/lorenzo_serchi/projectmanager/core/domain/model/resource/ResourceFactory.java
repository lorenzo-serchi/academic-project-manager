/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resource;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DomainModelFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

public final class ResourceFactory extends DomainModelFactory {

  private ResourceFactory() {
    // This utility class should not be instantiated
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * space}.
   */
  public static @Nonnull Resource.Builder newResourceBuilder(
      @Nonnull Assignment assignment,
      @Nonnull ResourceName name,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    return Resource.newBuilder(ResourceIdExt.of(randomId()), assignment, name, creator, now);
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * space}.
   */
  public static @Nonnull Resource initializeRoot(
      @Nonnull Assignment assignment, @Nonnull SpaceMember creator, @Nonnull Instant now) {
    return Resource.ofRoot(ResourceIdExt.of(randomId()), assignment, creator, now);
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * space}.
   */
  public static @Nonnull Resource initializeHome(
      @Nonnull Assignment assignment,
      @Nonnull Resource root,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    return Resource.ofHome(ResourceIdExt.of(randomId()), assignment, root, creator, now);
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * space}.
   */
  public static @Nonnull Resource initializeTrash(
      @Nonnull Assignment assignment,
      @Nonnull Resource root,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    return Resource.ofTrash(ResourceIdExt.of(randomId()), assignment, root, creator, now);
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * space}.
   */
  public static @Nonnull Resource initializeArchive(
      @Nonnull Assignment assignment,
      @Nonnull Resource root,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    return Resource.ofArchive(ResourceIdExt.of(randomId()), assignment, root, creator, now);
  }
}
