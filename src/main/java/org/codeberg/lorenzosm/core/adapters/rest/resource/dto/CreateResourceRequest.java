/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.resource.dto;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.core.EntityPart;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

// TDOO: implement
// FIXME: deserializing multipart-form data in a record does not seem to be possible in a portable way
@Schema(description = "Request to create a resource.")
public record CreateResourceRequest(
//    @FormParam("meta")
    @NotNull(message = "{resource.create.meta.required}")
    @Nonnull EntityPart meta,

//    @FormParam("data")
    @Nullable EntityPart data
){}
