/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.user;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.transaction.TransactionScoped;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaBaseRepository;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.util.pagination.CursoredPage;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserCursor;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserQueryRepository;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserRepository;

@TransactionScoped
public class JpaUserRepository extends JpaBaseRepository<User, UserCursor>
    implements UserRepository, UserQueryRepository {

  private final UserProjector userProjector;

  @Inject
  public JpaUserRepository(
      @Nonnull JpaUserSpecificationMapper specificationMapper,
      @Nonnull JpaUserSortRuleMapper sortRuleMapper,
      @Nonnull UserProjector userProjector,
      @Nonnull EntityManager em,
      @Nonnull JpaRepositoryConfig repositoryConfig) {
    super(specificationMapper, sortRuleMapper, User.class, em, repositoryConfig);
    this.userProjector = userProjector;
  }

  @Override
  public Optional<User> findById(
      @Nonnull UserId userId, @Nonnull EntityLoadStrategy<User> loadStrategy) {
    final TypedQuery<User> q =
        em.createQuery("""
                SELECT u
                FROM User u
                WHERE u.userId = :userId
                """, User.class)
            .setParameter("userId", userId);
    User user = null;
    try {
      user = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(user);
  }

  @Override
  public @Nonnull Set<User> findByIds(
      @Nonnull Set<UserId> userIds, @Nonnull EntityLoadStrategy<User> loadStrategy) {
    if (userIds.isEmpty()) {
      return emptySet();
    }
    final TypedQuery<User> q =
        em.createQuery("""
                SELECT u
                FROM User u
                WHERE u.userId IN :userIds
                """, User.class)
            .setParameter("userIds", userIds);
    return super.applyLoadStrategy(q, loadStrategy).getResultStream().collect(Collectors.toSet());
  }

  @Override
  public Optional<User> findByEmail(
      @Nonnull String email, @Nonnull EntityLoadStrategy<User> loadStrategy) {
    final TypedQuery<User> q =
        em.createQuery("""
                SELECT u
                FROM User u
                WHERE u.email= :email
                """, User.class)
            .setParameter("email", email);
    User user = null;
    try {
      user = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(user);
  }

  @Override
  public Optional<User> findByUsername(
      @Nonnull String username, @Nonnull EntityLoadStrategy<User> loadStrategy) {
    final TypedQuery<User> q =
        em.createQuery("""
                SELECT u
                FROM User u
                WHERE u.username= :username
                """, User.class)
            .setParameter("username", username);
    User user = null;
    try {
      user = super.applyLoadStrategy(q, loadStrategy).getSingleResult();
    } catch (NoResultException ignored) {
      // method returns a nullable Optional
    }
    return Optional.ofNullable(user);
  }

  @Override
  public @Nonnull CursoredPage<UserEntityDto> findAll(@Nonnull Query<User, UserCursor> query) {
    final CriteriaBuilder cb = em.getCriteriaBuilder();

    final CriteriaQuery<UserEntityDto> cq = cb.createQuery(UserEntityDto.class);

    final Root<User> user = cq.from(User.class);
    cq.select(userProjector.project(user, cb));

    return super.findAll(user, query, cq, u -> new UserCursor(u.id(), u.lastName(), u.createdAt()));
  }
}
