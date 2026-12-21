/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.faq;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Join;
import java.time.Clock;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.projector.JpaProjector;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.util.JpaUtils;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.HeadlineOptions;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.util.TypeRef;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.faq.in.query.FaqSortRule.FaqSortField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqAnswer_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqQuestion;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space_;

@ApplicationScoped
public class JpaFaqProjectionBundle
    implements JpaProjectionBundle<
        Faq,
        FaqEntityDtoPartial,
        FaqCursor,
        JpaBasicProjection,
        FaqListOptionalField,
        FaqListQuery> {

  private static final TypeRef<JpaBasicProjection> PROJECTION_TYPE =
      new TypeRef<JpaBasicProjection>() {};

  // non-optional fields
  private static final String DB_ID_ALIAS = "faq_id";
  private static final String FAQ_ID_ALIAS = "faq_faqId";
  private static final String QUESTION_ALIAS = "faq_question";
  private static final String ANSWER_SUMMARY_ALIAS = "faq_answerSummary";
  private static final String DRAFTED_ALIAS = "faq_drafted";
  private static final String CREATED_AT_ALIAS = "faq_createdAt";
  private static final String MODIFIED_AT_ALIAS = "faq_modifiedAt";
  private static final String SPACE_ID_ALIAS = "faq_spaceId";
  // fields for cursor
  private static final String TEXT_SEARCH_QUERY_RELEVANCE_ALIAS = "topic_textSearchQueryRelevance";

  private final Clock clock;
  private final JpaUtils jpaUtils;

  @Inject
  public JpaFaqProjectionBundle(@Nonnull Clock clock, @Nonnull JpaUtils jpaUtils) {
    this.clock = clock;
    this.jpaUtils = jpaUtils;
  }

  @Override
  public @Nonnull JpaProjector<Faq, FaqListQuery, FaqListOptionalField, JpaBasicProjection>
      getProjector() {
    return (faq, query, optionalFieldsJob, ctx) -> {
      // TODO [refactor] use a Null Object Pattern instead
      final String textSearchQuery;
      final HeadlineOptions answerHeadlineOptions;
      final Integer answerSummaryCutoff;
      if (query != null) {
        textSearchQuery = query.textSearchQuery();
        answerHeadlineOptions = query.answerHeadlineOptions();
        answerSummaryCutoff = query.answerSummaryCutoff();
      } else {
        textSearchQuery = null;
        answerHeadlineOptions = null;
        answerSummaryCutoff = null;
      }

      // non-optional fields
      final Join<Faq, Space> faqSpace = ctx.join(faq, Faq_.space);
      final var proj =
          JpaBasicProjection.newBuilder()
              .addSelections(
                  faq.get(AbstractBaseEntity_.id).alias(DB_ID_ALIAS),
                  faq.get(Faq_.faqId).alias(FAQ_ID_ALIAS),
                  faq.get(Faq_.question).alias(QUESTION_ALIAS),
                  textSearchQuery != null
                      ? jpaUtils
                          .highlightMatchingText(
                              faq.get(Faq_.answer).get(FaqAnswer_.answerText),
                              textSearchQuery,
                              answerHeadlineOptions)
                          .alias(ANSWER_SUMMARY_ALIAS)
                      : jpaUtils
                          .truncateWithEllipsis(
                              faq.get(Faq_.answer).get(FaqAnswer_.answerText), answerSummaryCutoff)
                          .alias(ANSWER_SUMMARY_ALIAS),
                  faq.get(Faq_.drafted).alias(DRAFTED_ALIAS),
                  faq.get(Faq_.createdAt).alias(CREATED_AT_ALIAS),
                  faq.get(Faq_.modifiedAt).alias(MODIFIED_AT_ALIAS),
                  faqSpace.get(Space_.spaceId).alias(SPACE_ID_ALIAS));

      // fields for cursor
      if (textSearchQuery != null) {
        proj.addSelection(
            jpaUtils
                .textSearchQueryRelevance(faq.get(Faq_.searchVector), textSearchQuery)
                .alias(TEXT_SEARCH_QUERY_RELEVANCE_ALIAS));
      }

      return proj.build();
    };
  }

  @Override
  public @Nonnull TypeRef<JpaBasicProjection> getProjectionType() {
    return PROJECTION_TYPE;
  }

  @Override
  public @Nonnull JpaTupleExtractor<FaqEntityDtoPartial> getEntityDtoExtractor() {
    return (proj, tuple) ->
        new FaqEntityDtoPartial(
            // non-optional fields
            proj.get(DB_ID_ALIAS, Long.class, tuple),
            proj.get(FAQ_ID_ALIAS, FaqIdExt.class, tuple),
            proj.get(QUESTION_ALIAS, FaqQuestion.class, tuple),
            proj.get(ANSWER_SUMMARY_ALIAS, String.class, tuple),
            proj.get(DRAFTED_ALIAS, Boolean.class, tuple),
            proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
            proj.get(MODIFIED_AT_ALIAS, Instant.class, tuple),
            proj.get(SPACE_ID_ALIAS, SpaceIdExt.class, tuple));
  }

  @Override
  public @Nonnull JpaCursorExtractor<FaqCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        FaqCursor.of(
            FieldCursor.ofNullable(
                proj.get(DB_ID_ALIAS, Long.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                proj.getOrNull(TEXT_SEARCH_QUERY_RELEVANCE_ALIAS, Double.class, tuple),
                sortRules.getDirectionForSimilarityOrNull()),
            FieldCursor.ofNullable(
                proj.get(QUESTION_ALIAS, FaqQuestion.class, tuple).getText(),
                sortRules.getDirectionForFieldOrNull(FaqSortField.QUESTION)),
            FieldCursor.ofNullable(
                proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(FaqSortField.CREATED_AT)),
            clock.instant());
  }
}
