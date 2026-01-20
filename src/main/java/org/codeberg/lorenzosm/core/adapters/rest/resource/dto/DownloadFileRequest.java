/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.resource.dto;


import jakarta.annotation.Nonnull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

@Schema(name = "DownloadFileQuery", description = "Query to download the data for a file.")
public record DownloadFileRequest (

    @PathParam("id")
    @Parameter(description = "Identifier of the file.", required = true)
    @NotEmpty(message = "{resource.download.file_id.blank}")
    @Nonnull String fileId){}

