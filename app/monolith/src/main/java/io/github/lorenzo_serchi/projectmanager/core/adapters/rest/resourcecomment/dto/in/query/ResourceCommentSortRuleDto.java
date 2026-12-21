/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.in.query;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.resourcecomment.dto.in.query.ResourceCommentSortRuleDto.ResourceCommentSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "ResourceCommentSortRule",
    description = "Sorting rule to order resource comments by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"created_at:desc"})
public record ResourceCommentSortRuleDto(
    @NotNull ResourceCommentSortRuleDto.ResourceCommentSortFieldDto sortField,
    @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<ResourceCommentSortFieldDto> {
  @Schema(
      name = "ResourceCommentSortField",
      description =
          """
          Available fields to sort resource comments by. Values (case-insensitive):
          • created_at - Creation date of the comment.""")
  public enum ResourceCommentSortFieldDto implements SortFieldDto {
    CREATED_AT,
  }
}
