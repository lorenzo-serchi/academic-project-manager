/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.rest.resourceaction;

import static org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.either;
import static org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.whenever;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceActionSpecification.resourceIsNotPublished;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceActionSpecification.userIsAdvisorOfTheAssignmentOfTheResource;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceActionSpecification.userIsCandidateOfTheAssignmentOfTheResource;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceActionSpecification.userIsMemberOfTheSpaceOfTheResource;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.auth.AuthzUtils;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.auth.UserIdentity;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.TrueSpec;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.resourceaction.in.query.ResourceActionListQuery;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourceaction.ResourceAction;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;

@ApplicationScoped
public class ResourceActionAuthorizationService {

  private final AuthzUtils authzUtils;
  private final UserIdentity subject;

  @Inject
  ResourceActionAuthorizationService(
      @Nonnull AuthzUtils authzUtils, @Nonnull UserIdentity subject) {
    this.authzUtils = authzUtils;
    this.subject = subject;
  }

  @Nonnull
  ResourceActionListQuery authorizeResourceActionListQuery(@Nonnull ResourceActionListQuery query) {
    return ResourceActionListQuery.newBuilder(query).andFilterBy(getAuthorizationFilters()).build();
  }

  // policy for reading
  // FIXME [maintainability] [security] this is identical to the policy for reading resources
  private @Nonnull Specification<ResourceAction> getAuthorizationFilters() {
    final UserIdExt subjectId = authzUtils.assertAuthenticated();
    if (subject.isAdmin()) {
      return TrueSpec.instance();
    } else if (subject.isProfessor()) {
      return userIsMemberOfTheSpaceOfTheResource(subjectId);
    } else if (subject.isStudent()) {
      return userIsMemberOfTheSpaceOfTheResource(subjectId)
          .and(
              whenever(resourceIsNotPublished())
                  .then(
                      either(
                          userIsCandidateOfTheAssignmentOfTheResource(subjectId),
                          userIsAdvisorOfTheAssignmentOfTheResource(subjectId))));
    } else {
      throw new ForbiddenException();
    }
  }
}
