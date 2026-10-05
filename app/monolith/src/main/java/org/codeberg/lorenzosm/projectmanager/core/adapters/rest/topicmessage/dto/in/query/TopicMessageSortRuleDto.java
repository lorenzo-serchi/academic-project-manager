/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.topicmessage.dto.in.query;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.sorting.SortDirectionDto;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.sorting.SortFieldDto;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.sorting.SortRuleDto;
import org.codeberg.lorenzosm.projectmanager.core.adapters.rest.topicmessage.dto.in.query.TopicMessageSortRuleDto.TopicMessageSortFieldDto;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(
    name = "TopicMessageSortRule",
    description = "Sorting rule to order messages by.",
    type = SchemaType.STRING,
    format = "sort_field:sort_direction",
    examples = {"created_at:desc"})
public record TopicMessageSortRuleDto(
    @Nonnull TopicMessageSortFieldDto sortField, @Nonnull SortDirectionDto sortDirection)
    implements SortRuleDto<TopicMessageSortFieldDto> {

  @Schema(
      name = "TopicMessageSortField",
      description =
          """
          Available fields to sort messages by. Values (case-insensitive):
          • created_at - Creation date of the message.""")
  public enum TopicMessageSortFieldDto implements SortFieldDto {
    CREATED_AT
  }
}
