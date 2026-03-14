/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.user;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.From;
import jakarta.persistence.criteria.Selection;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity_;
import org.codeberg.lorenzosm.core.application.services.user.internal.UserEntityDto;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserProfile_;
import org.codeberg.lorenzosm.core.domain.model.user.User_;

@Dependent
public class UserProjector {

  public @Nonnull Selection<UserEntityDto> project(
      @Nonnull From<?, User> user, @Nonnull CriteriaBuilder cb) {
    return cb.construct(
        UserEntityDto.class,
        user.get(AbstractBaseEntity_.id),
        user.get(User_.userId),
        user.get(User_.firstName),
        user.get(User_.lastName),
        user.get(User_.username),
        user.get(User_.profile).get(UserProfile_.summary),
        user.get(User_.profile).get(UserProfile_.profilePicture),
        user.get(User_.profile).get(UserProfile_.contactEmail),
        user.get(User_.createdAt));
  }
}
