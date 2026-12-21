/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query;

import jakarta.annotation.Nonnull;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record FaqFetchRequest(
    @PathParam("id") @Parameter(description = "Identifier of the FAQ.", required = true)
        String faqId,
    @Valid @BeanParam FaqFetchOptionsDto fetchOptions) {

  public static @Nonnull FaqFetchRequest ofDefault(@Nonnull String faqId) {
    return new FaqFetchRequest(faqId, FaqFetchOptionsDto.ofDefault());
  }
}
