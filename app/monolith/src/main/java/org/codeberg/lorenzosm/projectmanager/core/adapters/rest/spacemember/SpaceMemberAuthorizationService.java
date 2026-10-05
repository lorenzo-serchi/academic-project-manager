/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.spacemember;

import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberIdIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.spaceMemberUserIdIs;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.userIsMemberOfTheSpaceOfTheSpaceMember;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberSpecification.userIsOrganizerOfTheSpaceOfTheSpaceMember;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.auth.AuthzUtils;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.auth.UserIdentity;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.AuthzCapability;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberFetchQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.in.query.SpaceMemberListQuery;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.out.SpaceMemberCapabilities;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.spacemember.out.SpaceMemberDto;
import org.codeberg.lorenzosm.projectmanager.core.application.services.SpaceMemberService;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMemberIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class SpaceMemberAuthorizationService {

  private final SpaceMemberService spaceMemberService;
  private final UserIdentity subject;
  private final AuthzUtils authzUtils;

  @Inject
  SpaceMemberAuthorizationService(
      @Nonnull UserIdentity subject,
      @Nonnull SpaceMemberService spaceMemberService,
      @Nonnull AuthzUtils authzUtils) {
    this.spaceMemberService = spaceMemberService;
    this.subject = subject;
    this.authzUtils = authzUtils;
  }

  @Nonnull
  UserIdExt authorizeSpaceMemberCreation() {
    return doAuthorizeSpaceMemberCreation();
  }

  @Nonnull
  UserIdExt authorizeSpaceMemberUpdate(@Nonnull SpaceMemberIdExt spaceMemberId) {
    return doAuthorizeSpaceMemberWrite(spaceMemberId);
  }

  void authorizeSpaceMemberLeaving(@Nonnull SpaceMemberIdExt spaceMemberId) {
    doAuthorizeSpaceMemberLeaving(spaceMemberId);
  }

  @Nonnull
  SpaceMemberFetchQuery authorizeSpaceMemberFetchQuery(@Nonnull SpaceMemberFetchQuery query) {
    if (!spaceMemberService.existsToSatisfy(
        spaceMemberIdIs(query.spaceMemberId()).and(getAuthorizationFilters()))) {
      throw SpaceMemberException.ofNotFound(query.spaceMemberId());
    }
    return query;
  }

  @Nonnull
  SpaceMemberListQuery authorizeSpaceMemberListQuery(@Nonnull SpaceMemberListQuery query) {
    return SpaceMemberListQuery.newBuilder(query).andFilterBy(getAuthorizationFilters()).build();
  }

  public @Nonnull AuthzCapability isCreationAuthorized() {
    return AuthzCapability.fromAuthzAssertion(this::doAuthorizeSpaceMemberCreation);
  }

  @Nonnull
  SpaceMemberCapabilities<AuthzCapability> getAuthzCapabilities(SpaceMemberDto spaceMember) {
    final AuthzCapability writeCapability =
        AuthzCapability.fromAuthzAssertion(
            () -> doAuthorizeSpaceMemberWrite(SpaceMemberIdExt.of(spaceMember.id())));
    return new SpaceMemberCapabilities<>(
        writeCapability, writeCapability, AuthzCapability.ofGranted());
  }

  // write policy
  private @Nonnull UserIdExt doAuthorizeSpaceMemberCreation() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isStudent()) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  /** <strong>Performance note</strong>: 0-1 queries are performed. */
  private @Nonnull UserIdExt doAuthorizeSpaceMemberWrite(@Nonnull SpaceMemberIdExt spaceMemberId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (!subject.isStudent()) {
      throw new ForbiddenException();
    }
    // FIXME [security] if the space member has left, then it should not be modifiable by the user
    //  it represents
    if (!spaceMemberService.existsToSatisfy(
        spaceMemberIdIs(spaceMemberId).and(spaceMemberUserIdIs(subjectId)))) {
      throw new ForbiddenException();
    }
    return subjectId;
  }

  /** <strong>Performance note</strong>: 0-1 queries is performed. */
  private void doAuthorizeSpaceMemberLeaving(@Nonnull SpaceMemberIdExt spaceMemberId) {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isProfessor()
            && !spaceMemberService.existsToSatisfy(
                spaceMemberIdIs(spaceMemberId)
                    .and(userIsOrganizerOfTheSpaceOfTheSpaceMember(subjectId)))
        || (subject.isStudent()
            && !spaceMemberService.existsToSatisfy(
                spaceMemberIdIs(spaceMemberId).and(spaceMemberUserIdIs(subjectId))))
        || (!subject.isProfessor()) && !subject.isStudent()) {
      throw new ForbiddenException();
    }
  }

  // read policy
  private @Nonnull Specification<SpaceMember> getAuthorizationFilters() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor() || subject.isStudent()) {
      return userIsMemberOfTheSpaceOfTheSpaceMember(subjectId);
    } else {
      throw new ForbiddenException();
    }
  }
}
