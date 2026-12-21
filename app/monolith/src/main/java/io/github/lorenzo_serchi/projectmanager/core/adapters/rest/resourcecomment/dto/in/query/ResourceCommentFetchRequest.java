/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.in.query;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record ResourceCommentFetchRequest(
    @PathParam("id") @Parameter(description = "Identifier of the comment.", required = true)
        String commentId,
    @Valid @BeanParam ResourceCommentFetchOptionsDto fetchOptions) {

  public static @Nonnull ResourceCommentFetchRequest ofDefault(@Nonnull String commentId) {
    return new ResourceCommentFetchRequest(commentId, ResourceCommentFetchOptionsDto.ofDefault());
  }
}
