/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.faq.dto.in.query;

import jakarta.annotation.Nullable;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.QueryParam;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record FaqListRequest(
    @QueryParam("text_search_query")
        @Parameter(
            description =
                "Text search query used to filter, rank, and order results by. Takes precedence on"
                    + " any other sort rule. The returned answer summary is a headline with"
                    + " relevant text highlighted. The headline is made up of at most '"
                    + FaqListOptionsDto.MAX_FRAGMENTS_KEY
                    + "' fragments, each with ["
                    + FaqListOptionsDto.MIN_WORDS_KEY
                    + ", "
                    + FaqListOptionsDto.MAX_WORDS_KEY
                    + "] words.")
        @Nullable
        String textSearchQuery,
    @QueryParam("space_id")
        @Parameter(description = "Identifier of the space that the FAQs must belong to.")
        @Nullable
        String spaceId,
    @QueryParam("drafted")
        @Parameter(description = "Determines if the FAQ must be drafted.")
        @Nullable
        Boolean drafted,
    @QueryParam("label_id_in")
        @Parameter(
            description =
                "Identifiers of labels that FAQs must be assigned with. Note that, since labels"
                    + " are hierarchical, specifying a label will also include FAQs that are"
                    + " assigned with any descendant of that label.")
        Set<String> labelIds,
    @QueryParam("sort")
        @Parameter(
            description =
                "Sorting rules to apply to the FAQs. Latest value is chosen for a sort field, if"
                    + " multiple exist. Order of application is also determined by the latest"
                    + " occurrence.")
        List<@Valid FaqSortRuleDto> sortRules,
    @Valid @BeanParam FaqListOptionsDto listOptions,
    @Valid @BeanParam PaginationOptionsDto paginationOptions) {}
