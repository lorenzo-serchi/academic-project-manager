/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label.dto.in.query;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record LabelFetchRequest(
    @PathParam("id") @Parameter(description = "Identifier of the label.", required = true)
        String labelId,
    @Valid @BeanParam LabelFetchOptionsDto fetchOptions) {

  public static @Nonnull LabelFetchRequest ofDefault(@Nonnull String labelId) {
    return new LabelFetchRequest(labelId, LabelFetchOptionsDto.ofDefault());
  }
}
