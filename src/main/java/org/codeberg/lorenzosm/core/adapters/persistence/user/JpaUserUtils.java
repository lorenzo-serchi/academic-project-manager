/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.user;

import static org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.userFullNameContains;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.User_;

@Dependent
public class JpaUserUtils {

  private final JpaUserSpecificationMapper userSpecificationMapper;
  private final UserProjector userProjector;

  public JpaUserUtils(
      @Nonnull JpaUserSpecificationMapper specificationMapper,
      @Nonnull UserProjector userProjector) {
    this.userSpecificationMapper = specificationMapper;
    this.userProjector = userProjector;
  }

  /** Returns a subquery to filter for users where the user's full name contains the substring. */
  public @Nonnull Subquery<User> usersWhereFullNameContainsSubstring(
      @Nonnull String substring, @Nonnull CriteriaQuery<?> cq, @Nonnull CriteriaBuilder cb) {
    // predicate to filter for users whose full name contains the substring
    final Subquery<User> sq = cq.subquery(User.class);
    final Root<User> user = sq.from(User.class);
    final Predicate userFullNameContainsSubstring =
        userSpecificationMapper
            .toJpa(userFullNameContains(substring))
            .toCriteriaPredicate(user, cq, cb);

    return sq.select(user).where(userFullNameContainsSubstring);
  }

  /** Fetches users from the given user ids and collects them in a map keyed by the id. */
  public @Nonnull Map<UserId, UserEntityDto> getUsers(
      @Nonnull Set<UserId> userIds, @Nonnull EntityManager em) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();
    final CriteriaQuery<UserEntityDto> cq = cb.createQuery(UserEntityDto.class);
    final Root<User> user = cq.from(User.class);
    return em.createQuery(
            cq.select(userProjector.project(user, cb)).where(user.get(User_.userId).in(userIds)))
        .getResultStream()
        .collect(Collectors.toMap(UserEntityDto::userId, Function.identity()));
  }
}
