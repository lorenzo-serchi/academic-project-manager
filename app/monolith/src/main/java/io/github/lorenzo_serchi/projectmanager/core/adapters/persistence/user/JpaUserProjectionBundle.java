/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.user;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.Tuple;
import java.time.Clock;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaAbstractBaseProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.JpaBasicProjection;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.bundle.JpaProjectionBundle;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaCursorExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.extraction.JpaTupleExtractor;
import io.github.lorenzo_serchi.projectmanager.common.adapters.persistence.projection.projector.JpaProjector;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.in.FieldCursor;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import io.github.lorenzo_serchi.projectmanager.common.util.TypeRef;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserCursor;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserListOptionalField;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.user.in.query.UserSortRule.UserSortField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Email;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Phone;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.Picture;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserAbout;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserProfile_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserSummary;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User_;

@ApplicationScoped
public class JpaUserProjectionBundle
    implements JpaProjectionBundle<
        User,
        UserEntityDtoPartial,
        UserCursor,
        JpaBasicProjection,
        UserListOptionalField,
        UserListQuery> {

  // non-optional fields
  static final String DB_ID_ALIAS = "user_id";
  private static final TypeRef<JpaBasicProjection> PROJECTION_TYPE =
      new TypeRef<JpaBasicProjection>() {};
  private static final String USER_ID_ALIAS = "user_userId";
  private static final String FIRST_NAME_ALIAS = "user_firstName";
  private static final String LAST_NAME_ALIAS = "user_lastName";
  private static final String USERNAME_ALIAS = "user_username";
  private static final String CREATED_AT_ALIAS = "user_createdAt";
  // optional fields
  private static final String EMAIL_ALIAS = "user_email";
  private static final String EMAIL_VERIFIED_ALIAS = "user_emailVerified";
  private static final String CONTACT_EMAIL_ALIAS = "user_contactEmail";
  private static final String CONTACT_PHONE_ALIAS = "user_contactPhone";
  private static final String ABOUT_ALIAS = "user_about";
  private static final String SUMMARY_ALIAS = "user_summary";
  private static final String PROFILE_PICTURE_ALIAS = "user_profilePicture";

  private final Clock clock;

  @Inject
  public JpaUserProjectionBundle(@Nonnull Clock clock) {
    this.clock = clock;
  }

  @Override
  public @Nonnull JpaProjector<User, UserListQuery, UserListOptionalField, JpaBasicProjection>
      getProjector() {
    return (user, query, optionalFieldsJob, ctx) -> {
      // non-optional fields
      final var proj =
          JpaBasicProjection.newBuilder()
              .addSelections(
                  user.get(AbstractBaseEntity_.id).alias(DB_ID_ALIAS),
                  user.get(User_.userId).alias(USER_ID_ALIAS),
                  user.get(User_.firstName).alias(FIRST_NAME_ALIAS),
                  user.get(User_.lastName).alias(LAST_NAME_ALIAS),
                  user.get(User_.username).alias(USERNAME_ALIAS),
                  user.get(User_.createdAt).alias(CREATED_AT_ALIAS));
      // optional fields
      for (UserListOptionalField fieldToInclude : optionalFieldsJob.getMissing()) {
        switch (fieldToInclude) {
          case EMAIL -> {
            proj.addSelection(user.get(User_.email).alias(EMAIL_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case EMAIL_VERIFIED -> {
            proj.addSelection(user.get(User_.emailVerified).alias(EMAIL_VERIFIED_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case CONTACT_EMAIL -> {
            proj.addSelection(
                user.get(User_.profile).get(UserProfile_.contactEmail).alias(CONTACT_EMAIL_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case CONTACT_PHONE -> {
            proj.addSelection(
                user.get(User_.profile).get(UserProfile_.contactPhone).alias(CONTACT_PHONE_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case ABOUT -> {
            proj.addSelection(user.get(User_.profile).get(UserProfile_.about).alias(ABOUT_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case SUMMARY -> {
            proj.addSelection(
                user.get(User_.profile).get(UserProfile_.summary).alias(SUMMARY_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
          case PROFILE_PICTURE_URL -> {
            proj.addSelection(
                user.get(User_.profile)
                    .get(UserProfile_.profilePicture)
                    .alias(PROFILE_PICTURE_ALIAS));
            optionalFieldsJob.setHandled(fieldToInclude);
          }
        }
      }
      return proj.build();
    };
  }

  @Override
  public @Nonnull TypeRef<JpaBasicProjection> getProjectionType() {
    return PROJECTION_TYPE;
  }

  @Override
  public @Nonnull JpaTupleExtractor<UserEntityDtoPartial> getEntityDtoExtractor() {
    return (proj, tuple) ->
        new UserEntityDtoPartial(
            // non-optional fields
            proj.get(DB_ID_ALIAS, Long.class, tuple),
            proj.get(USER_ID_ALIAS, UserIdExt.class, tuple),
            proj.get(FIRST_NAME_ALIAS, String.class, tuple),
            proj.get(LAST_NAME_ALIAS, String.class, tuple),
            proj.get(USERNAME_ALIAS, String.class, tuple),
            proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
            // optional fields
            proj.getOrNull(EMAIL_ALIAS, String.class, tuple),
            proj.getOrNull(EMAIL_VERIFIED_ALIAS, Boolean.class, tuple),
            proj.getOrNull(CONTACT_EMAIL_ALIAS, Email.class, tuple),
            proj.getOrNull(CONTACT_PHONE_ALIAS, Phone.class, tuple),
            proj.getOrNull(ABOUT_ALIAS, UserAbout.class, tuple),
            proj.getOrNull(SUMMARY_ALIAS, UserSummary.class, tuple),
            proj.getOrNull(PROFILE_PICTURE_ALIAS, Picture.class, tuple));
  }

  @Override
  public @Nonnull JpaCursorExtractor<UserCursor> getCursorExtractor() {
    return (proj, sortRules, tuple) ->
        UserCursor.of(
            FieldCursor.ofNullable(
                proj.get(DB_ID_ALIAS, Long.class, tuple), sortRules.getDirectionForId()),
            FieldCursor.ofNullable(
                proj.get(LAST_NAME_ALIAS, String.class, tuple),
                sortRules.getDirectionForFieldOrNull(UserSortField.LAST_NAME)),
            FieldCursor.ofNullable(
                proj.get(CREATED_AT_ALIAS, Instant.class, tuple),
                sortRules.getDirectionForFieldOrNull(UserSortField.CREATED_AT)),
            clock.instant());
  }

  public @Nullable String extractLastNameOrNull(
      @Nullable JpaAbstractBaseProjection proj, @Nonnull Tuple tuple) {
    return proj == null ? null : proj.get(LAST_NAME_ALIAS, String.class, tuple);
  }

  public @Nonnull UserIdExt extractUserId(
      @Nonnull JpaAbstractBaseProjection proj, @Nonnull Tuple tuple) {
    return proj.get(USER_ID_ALIAS, UserIdExt.class, tuple);
  }
}
