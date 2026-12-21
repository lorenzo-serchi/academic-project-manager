/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.request.out;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "RequestsPage",
    description =
        "A cursored page of requests. More requests may be fetched via cursor-based pagination.")
public final class RequestsCursoredPageDto extends CursoredPageDto<RequestDto> {
  // this exists solely for OpenAPI documentation
}
