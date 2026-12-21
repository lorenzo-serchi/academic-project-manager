/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.label;

import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.labelIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.userIsMemberOfTheSpaceOfTheLabel;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelSpecification.userIsOrganizerOfTheSpaceOfTheLabel;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.AuthzUtils;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.auth.UserIdentity;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.command.LabelCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelFetchQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.in.query.LabelListQuery;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelCapabilities;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.label.out.LabelDto;
import io.github.lorenzo_serchi.projectmanager.core.application.services.LabelService;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class LabelAuthorizationService {

  private final LabelService labelService;
  private final UserIdentity subject;
  private final AuthzUtils authzUtils;

  @Inject
  LabelAuthorizationService(
      @Nonnull LabelService labelService,
      @Nonnull UserIdentity subject,
      @Nonnull AuthzUtils authzUtils) {
    this.labelService = labelService;
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  public @Nonnull UserIdExt authorizeLabelCreation(@Nonnull LabelCreationCommand creationCmd) {
    return doAuthorizeLabelCreation(creationCmd.spaceId());
  }

  @Nonnull
  UserIdExt authorizeLabelUpdate(@Nonnull LabelIdExt labelId) {
    return doAuthorizeLabelWrite(labelId);
  }

  void authorizeLabelTombstoning(@Nonnull LabelIdExt labelId) {
    doAuthorizeLabelWrite(labelId);
  }

  public @Nonnull LabelFetchQuery authorizeLabelFetchQuery(@Nonnull LabelFetchQuery query) {
    if (!labelService.existsToSatisfy(labelIdIs(query.labelId()).and(getAuthorizationFilters()))) {
      throw new ForbiddenException();
    }
    return query;
  }

  @Nonnull
  LabelListQuery authorizeLabelListQuery(@Nonnull LabelListQuery query) {
    return LabelListQuery.newBuilder(query).andFilterBy(getAuthorizationFilters()).build();
  }

  /** <strong>Performance note</strong>: 0-1 queries are performed */
  public @Nonnull LabelCapabilities<AuthzCapability> getAuthzCapabilities(
      @Nonnull LabelIdExt labelId) {
    return doGetAuthzCapabilities(labelId);
  }

  public @Nonnull AuthzCapability isLabelCreationAuthorized(@Nonnull SpaceIdExt spaceId) {
    return AuthzCapability.fromAuthzAssertion(() -> doAuthorizeLabelCreation(spaceId));
  }

  /** <strong>Performance note</strong>: 0-1 queries are performed */
  @Nonnull
  LabelCapabilities<AuthzCapability> getAuthzCapabilities(@Nonnull LabelDto label) {
    return doGetAuthzCapabilities(LabelIdExt.of(label.id()));
  }

  private @Nonnull LabelCapabilities<AuthzCapability> doGetAuthzCapabilities(
      @Nonnull LabelIdExt labelId) {
    final AuthzCapability writeCapability =
        AuthzCapability.fromAuthzAssertion(() -> doAuthorizeLabelWrite(labelId));
    return new LabelCapabilities<>(
        writeCapability, writeCapability, writeCapability, writeCapability, writeCapability);
  }

  // write policy
  private @Nonnull UserIdExt doAuthorizeLabelCreation(@Nonnull SpaceIdExt spaceId) {
    return authzUtils.assertSubjectIsOrganizerOfSpace(spaceId);
  }

  /** <strong>Performance note</strong>: 0-1 queries are performed */
  private @Nonnull UserIdExt doAuthorizeLabelWrite(@Nonnull LabelIdExt labelId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isProfessor()) {
      throw new ForbiddenException();
    }
    if (!labelService.existsToSatisfy(
        labelIdIs(labelId).and(userIsOrganizerOfTheSpaceOfTheLabel(subjectId)))) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  // read policy
  private @Nonnull Specification<Label> getAuthorizationFilters() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor() || subject.isStudent()) {
      return userIsMemberOfTheSpaceOfTheLabel(subjectId);
    } else {
      throw new ForbiddenException();
    }
  }
}
