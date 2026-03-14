/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.factories;

import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.adapters.persistence.PostgresJpaUtils;
import org.codeberg.lorenzosm.core.adapters.persistence.announcement.JpaAnnouncementSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.faq.JpaFaqSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.label.JpaLabelSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.space.JpaSpaceSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.space.JpaSpaceUtils;
import org.codeberg.lorenzosm.core.adapters.persistence.spacemember.JpaSpaceMemberSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.task.JpaTaskSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.team.JpaTeamSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.user.JpaUserSpecificationMapper;
import org.codeberg.lorenzosm.core.adapters.persistence.user.JpaUserUtils;
import org.codeberg.lorenzosm.core.adapters.persistence.user.UserProjector;

public class SpecificationMapperFactory {

  private SpecificationMapperFactory() {}

  public static @Nonnull JpaUserSpecificationMapper userSpecificationMapper() {
    return new JpaUserSpecificationMapper(new PostgresJpaUtils());
  }

  public static @Nonnull JpaAnnouncementSpecificationMapper announcementSpecificationMapper() {
    return new JpaAnnouncementSpecificationMapper(
        new JpaSpaceUtils(spaceSpecificationMapper()),
        new PostgresJpaUtils());
  }

  public static @Nonnull JpaFaqSpecificationMapper faqSpecificationMapper() {
    return new JpaFaqSpecificationMapper(new JpaSpaceUtils(spaceSpecificationMapper()));
  }

  public static @Nonnull JpaLabelSpecificationMapper labelSpecificationMapper() {
    return new JpaLabelSpecificationMapper(
        new JpaSpaceUtils(spaceSpecificationMapper()), new PostgresJpaUtils());
  }

  public static @Nonnull JpaSpaceSpecificationMapper spaceSpecificationMapper() {
    return new JpaSpaceSpecificationMapper(new PostgresJpaUtils());
  }

  public static @Nonnull JpaSpaceMemberSpecificationMapper spaceMemberSpecificationMapper() {
    return new JpaSpaceMemberSpecificationMapper(
        new JpaSpaceUtils(spaceSpecificationMapper()),
        new JpaUserUtils(userSpecificationMapper(), new UserProjector()));
  }

  public static @Nonnull JpaTaskSpecificationMapper taskSpecificationMapper() {
    return new JpaTaskSpecificationMapper(
        new JpaSpaceUtils(spaceSpecificationMapper()), new PostgresJpaUtils());
  }

  public static @Nonnull JpaTeamSpecificationMapper teamSpecificationMapper() {
    return new JpaTeamSpecificationMapper(
        SpecificationMapperFactory.userSpecificationMapper(),
        new JpaSpaceUtils(spaceSpecificationMapper()));
  }
}
