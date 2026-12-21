/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.topicmessage.dto.in.query;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.util.List;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record TopicMessageListRequest(
    @QueryParam("topic_id")
        @Parameter(description = "Identifier of the topic that the messages must belong to.")
        @Nullable
        String topicId,
    @QueryParam("parent_message")
        @Parameter(
            description = "Identifier of the message that the messages must have as their parent.")
        @Nullable
        String parentMessageId,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the messages. Latest value is chosen for a "
                    + "sort field, if multiple exist. Order of application is also determined by the latest "
                    + "occurrence.")
        List<TopicMessageSortRuleDto> sortRules,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {}
