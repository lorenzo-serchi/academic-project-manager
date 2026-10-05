/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.application.dto.resourcecomment.in.query;

import jakarta.annotation.Nonnull;
import java.util.Objects;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceCommentIdExt;

public record ResourceCommentFetchQuery(
    @Nonnull ResourceCommentIdExt commentId, @Nonnull ResourceCommentFetchOptions fetchOptions) {

  public ResourceCommentFetchQuery {
    Objects.requireNonNull(commentId);
    Objects.requireNonNull(fetchOptions);
  }
}
