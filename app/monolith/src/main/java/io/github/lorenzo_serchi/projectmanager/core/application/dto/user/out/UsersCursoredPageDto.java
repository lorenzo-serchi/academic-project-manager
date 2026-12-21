/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.user.out;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "UsersPage",
    description =
        "A cursored page of users. More users may be fetched via cursor-based pagination.")
public final class UsersCursoredPageDto extends CursoredPageDto<UserDto> {
  // this exists solely for OpenAPI documentation
}
