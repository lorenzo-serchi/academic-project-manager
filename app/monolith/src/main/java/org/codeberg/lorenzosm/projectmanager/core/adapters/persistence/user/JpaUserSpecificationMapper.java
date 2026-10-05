/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.adapters.persistence.user;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Subquery;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaContext;
import org.codeberg.lorenzosm.projectmanager.common.adapters.persistence.util.JpaUtils;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AbstractBaseEntity_;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.specification.Specification.LeafSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserSpecification;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserSpecification.ByCreatedAfterOrAt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserSpecification.ByCreatedBefore;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserSpecification.ByDbIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserSpecification.ByEmailVerified;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserSpecification.ByFirstName;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserSpecification.ByFullNameContains;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserSpecification.ByIdIn;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserSpecification.ByLastName;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserSpecification.ByRole;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User_;

@ApplicationScoped
public class JpaUserSpecificationMapper extends JpaBaseSpecificationMapper<User, Long> {

  private final JpaUtils jpaUtils;

  @Inject
  public JpaUserSpecificationMapper(@Nonnull JpaUtils jpaUtils) {
    super(User.class);
    this.jpaUtils = jpaUtils;
  }

  public @Nonnull Subquery<Long> getUserDbIdsMatching(
      @Nonnull Specification<User> userSpecification,
      @Nonnull JpaContext ctx,
      @Nonnull CriteriaBuilder cb) {
    return getAllDbIdsMatching(
        userSpecification, user -> user.get(AbstractBaseEntity_.id), Long.class, ctx, cb);
  }

  @Override
  protected final @Nonnull JpaSpecification<User> toJpaSpecification(
      @Nonnull LeafSpecification<User> spec) {
    if (spec instanceof UserSpecification userSpecification) {
      return switch (userSpecification) {
        case ByIdIn byIdIn -> toJpa(byIdIn);
        case ByDbIdIn byDbIdIn -> toJpa(byDbIdIn);
        case ByCreatedAfterOrAt byCreatedAfterOrAt -> toJpa(byCreatedAfterOrAt);
        case ByCreatedBefore byCreatedBefore -> toJpa(byCreatedBefore);
        case ByEmailVerified byEmailVerified -> toJpa(byEmailVerified);
        case ByFullNameContains byFullNameContains -> toJpa(byFullNameContains);
        case ByFirstName byFirstName -> toJpa(byFirstName);
        case ByLastName byLastName -> toJpa(byLastName);
        case ByRole byRole -> toJpa(byRole);
      };
    } else {
      throw new IllegalStateException("Unexpected value: " + spec);
    }
  }

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByIdIn s) {
    return (user, cb, ctx) -> user.get(User_.userId).in(s.ids());
  }

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByDbIdIn s) {
    return (user, cb, ctx) -> user.get(AbstractBaseEntity_.id).in(s.userDbIds());
  }

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByFullNameContains s) {
    return (user, cb, ctx) -> {
      final Expression<String> firstName = cb.lower(user.get(User_.firstName));
      final Expression<String> lastName = cb.lower(user.get(User_.lastName));
      final Expression<String> fullName =
          cb.concat(cb.concat(firstName, cb.literal(" ")), lastName);

      final String pattern = jpaUtils.getSubstringPattern(s.substring(), '#', true);

      return cb.like(fullName, pattern, '#');
    };
  }

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByFirstName s) {
    return (user, cb, ctx) -> {
      final Expression<String> firstNameLowercase = cb.lower(user.get(User_.firstName));
      final String targetLowercase = s.firstName().toLowerCase();

      return cb.equal(firstNameLowercase, targetLowercase);
    };
  }

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByLastName s) {
    return (user, cb, ctx) -> {
      final Expression<String> lastNameLowercase = cb.lower(user.get(User_.lastName));
      final String targetLowercase = s.lastName().toLowerCase();

      return cb.equal(lastNameLowercase, targetLowercase);
    };
  }

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByEmailVerified s) {
    return (user, cb, ctx) -> cb.equal(user.get(User_.emailVerified), s.value());
  }

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByCreatedBefore s) {
    return (user, cb, ctx) -> cb.lessThan(user.get(User_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (user, cb, ctx) -> cb.greaterThanOrEqualTo(user.get(User_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByRole s) {
    return (user, cb, ctx) -> cb.isMember(s.userRole(), user.get(User_.roles));
  }
}
