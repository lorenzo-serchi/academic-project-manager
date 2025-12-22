/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.user;

import static org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.userFullNameContains;
import static org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.userIdIsIn;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserQueryRepository;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;

@Dependent
public class JpaUserUtils {

  private final JpaUserSpecificationMapper userSpecificationMapper;
  // FIXME: [Clean Architecture] does the user query repository belong here?
  private final UserQueryRepository userQueryRepository;

  public JpaUserUtils(
      @Nonnull JpaUserSpecificationMapper specificationMapper,
      @Nonnull UserQueryRepository userQueryRepository) {
    this.userSpecificationMapper = specificationMapper;
    this.userQueryRepository = userQueryRepository;
  }

  /** Returns a subquery to filter for users where the user's full name contains the substring. */
  public @Nonnull Subquery<User> usersWhereFullNameContainsSubstring(
      @Nonnull String substring, @Nonnull CriteriaQuery<?> cq, @Nonnull CriteriaBuilder cb) {
    // predicate to filter for users whose full name contains the substring
    final Subquery<User> sq = cq.subquery(User.class);
    final Root<User> user = sq.from(User.class);
    final Predicate userFullNameContainsSubstring = userSpecificationMapper
        .toJpa(userFullNameContains(substring))
        .toCriteriaPredicate(user, cq, cb);

    return sq.select(user).where(userFullNameContainsSubstring);
  }

  /** Fetches users from the given user ids and collects them in a map keyed by the user DB id. */
  public @Nonnull Map<Long, UserEntityDto> getUsers(@Nonnull Set<UserId> userIds) {
    final Query<User> userQuery =
        Query.<User>newBuilder()
            .limit(userIds.size())
            .filter(userIdIsIn(userIds))
            .build();
    return userQueryRepository.findAll(userQuery)
        .getData().stream()
        .collect(Collectors.toMap(UserEntityDto::id, Function.identity()));
  }
}
