/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query;

import jakarta.annotation.Nullable;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.QueryParam;
import java.util.Set;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

public record SpaceListOptionsDto(
    @QueryParam("include")
        @Parameter(
            description =
                "Set of optional fields to include in each space. By default, none are included.")
        Set<SpaceListOptionalFieldDto> fieldsToInclude,
    @QueryParam("description_summary_cutoff")
        @Parameter(
            description =
                "Number of characters to include in the description summary when no text search"
                    + " query is applied. If unspecified, the whole description is included.")
        @PositiveOrZero(message = "{space.list.description_summary_cutoff.negative}")
        @Nullable
        Integer descriptionSummaryCutoff,
    @QueryParam(MAX_FRAGMENTS_KEY)
        @Parameter(
            description =
                "Maximum number of fragments that will be included in the description headline. If"
                    + " set to 0, a non-fragment based headline generation method."
                    + " Applies when a text search query is performed.")
        @DefaultValue(DEFAULT_MAX_FRAGMENTS_STRING)
        @PositiveOrZero(message = "{space.list.description_headline_max_fragments.negative}")
        Integer descriptionHeadlineMaxFragments,
    @QueryParam(MIN_WORDS_KEY)
        @Parameter(
            description =
                "Minimum number of words that will be included in each fragment of the description"
                    + " headline. Applies when a text search query is performed.")
        @DefaultValue(DEFAULT_MIN_WORDS_STRING)
        @Positive(message = "{space.list.description_headline_min_words.negative_or_0}")
        Integer descriptionHeadlineMinWords,
    @QueryParam(MAX_WORDS_KEY)
        @Parameter(
            description =
                "Maximum number of words that will be included in each fragment of the description"
                    + " headline. Applies when a text search query is performed.")
        @DefaultValue(DEFAULT_MAX_WORDS_STRING)
        @Positive(message = "{space.list.description_headline_max_words.negative_or_0}")
        Integer descriptionHeadlineMaxWords) {

  static final String MAX_FRAGMENTS_KEY = "description_headline_max_fragments";
  static final String MIN_WORDS_KEY = "description_headline_min_words";
  static final String MAX_WORDS_KEY = "description_headline_max_words";
  private static final String DEFAULT_MAX_FRAGMENTS_STRING = "5";
  private static final String DEFAULT_MIN_WORDS_STRING = "1";
  private static final String DEFAULT_MAX_WORDS_STRING = "50";

  // FIXME [api] is there a better approach? this shows the violation as a field violation
  @AssertTrue(message = "{space.list.min_words_must_be_less_than_max_words}")
  public boolean isMinWordsLessThanMaxWords() {
    return descriptionHeadlineMinWords < descriptionHeadlineMaxWords;
  }
}
