/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.faq.dto;

import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "FaqQuery", description = "Query to fetch a FAQ.")
public record GetFaqRequest(

    @PathParam("id")
    @Parameter(description = "Identifier of the FAQ.", required = true)
    @NotEmpty(message = "{faq.get.faq_id.blank}")
    @Nonnull String faqId) {}