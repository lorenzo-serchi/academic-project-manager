/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.user;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.criteria.Expression;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaUtils;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaBaseSpecificationMapper;
import org.codeberg.lorenzosm.common.adapters.persistence.specification.JpaSpecification;
import org.codeberg.lorenzosm.common.application.dto.in.Specification.LeafSpecification;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.ByCreatedAfterOrAt;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.ByCreatedBefore;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.ByEmailVerified;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.ByFirstName;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.ByFullNameContains;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.ByLastName;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.ByRole;
import org.codeberg.lorenzosm.core.application.dto.user.in.UserSpecification.ByUserIdIn;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.User_;

@Dependent
public class JpaUserSpecificationMapper extends JpaBaseSpecificationMapper<User> {

  private final JpaUtils jpaUtils;

  @Inject
  public JpaUserSpecificationMapper(@Nonnull JpaUtils jpaUtils) {
    this.jpaUtils = jpaUtils;
  }

  @Override
  protected @Nonnull JpaSpecification<User> toJpaSpecification(
      @Nonnull LeafSpecification<User> spec) {
    if (spec instanceof UserSpecification userSpecification) {
      return switch (userSpecification) {
        case ByUserIdIn byUserIdIn -> toJpa(byUserIdIn);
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

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByUserIdIn s) {
    return (user, cq, cb) -> user.get(User_.userId).in(s.ids());
  }

  // FIXME: [performance] define an index
  @Nonnull
  JpaSpecification<User> toJpa(@Nonnull ByFullNameContains s) {
    return (user, cq, cb) -> {
      final Expression<String> firstName = cb.lower(user.get(User_.firstName));
      final Expression<String> lastName = cb.lower(user.get(User_.lastName));
      final Expression<String> fullName =
          cb.concat(cb.concat(firstName, cb.literal(" ")), lastName);

      final String pattern = jpaUtils.getSubstringPattern(s.substring(), '#', true);

      return cb.like(fullName, pattern, '#');
    };
  }

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByFirstName s) {
    return (user, cq, cb) -> {
      final Expression<String> firstNameLowercase = cb.lower(user.get(User_.firstName));
      final String targetLowercase = s.firstName().toLowerCase();

      return cb.equal(firstNameLowercase, targetLowercase);
    };
  }

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByLastName s) {
    return (user, cq, cb) -> {
      final Expression<String> lastNameLowercase = cb.lower(user.get(User_.lastName));
      final String targetLowercase = s.lastName().toLowerCase();

      return cb.equal(lastNameLowercase, targetLowercase);
    };
  }

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByEmailVerified s) {
    return (user, cq, cb) -> cb.equal(user.get(User_.emailVerified), s.value());
  }

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByCreatedBefore s) {
    return (user, cq, cb) -> cb.lessThan(user.get(User_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByCreatedAfterOrAt s) {
    return (user, cq, cb) -> cb.greaterThanOrEqualTo(user.get(User_.createdAt), s.instant());
  }

  private @Nonnull JpaSpecification<User> toJpa(@Nonnull ByRole s) {
    return (user, cq, cb) -> cb.isMember(s.role(), user.get(User_.roles));
  }
}
