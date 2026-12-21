/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DomainModelFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;

public final class ResourceCommentFactory extends DomainModelFactory {

  private ResourceCommentFactory() {
    // This utility class should not be instantiated
  }

  public static @Nonnull ResourceComment initializeComment(
      @Nonnull Resource resource,
      @Nonnull ResourceCommentText text,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    return ResourceComment.of(ResourceCommentIdExt.of(randomId()), resource, text, creator, now);
  }
}
