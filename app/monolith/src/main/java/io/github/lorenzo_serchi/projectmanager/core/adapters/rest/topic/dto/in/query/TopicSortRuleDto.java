/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query;

import jakarta.validation.constraints.NotNull;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topic.dto.in.query.TopicSortRuleDto.TopicSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TopicSortRule",
    description = "Sorting rule to order topics by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"last_active_at:desc"})
public record TopicSortRuleDto(
    @NotNull TopicSortFieldDto sortField, @NotNull SortDirectionDto sortDirection)
    implements SortRuleDto<TopicSortFieldDto> {
  @Schema(
      name = "TopicSortField",
      description =
          """
          Available fields to sort topics by. Values (case-insensitive):
          • last_active_at - Last activity date of the topic
          • created_at - Creation date of the topic.""")
  public enum TopicSortFieldDto implements SortFieldDto {
    LAST_ACTIVE_AT,
    CREATED_AT,
  }
}
