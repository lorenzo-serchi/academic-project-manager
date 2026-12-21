/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.out;

import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "FaqsPage",
    description = "A cursored page of FAQs. More FAQs may be fetched via cursor-based pagination.")
public final class FaqsCursoredPageDto extends CursoredPageDto<FaqDto> {
  // this exists solely for OpenAPI documentation
}
