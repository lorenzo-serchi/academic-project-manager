/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.seeders;

import static org.codeberg.lorenzosm.testsupport.testdata.models.AnnouncementModels.ANNOUNCEMENT_MODEL;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.HashSet;
import java.util.Set;
import net.datafaker.Faker;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.core.domain.model.announcement.AnnouncementRepository;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.testsupport.factories.RepositoryFactory;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.AnnouncementGenerator;

@Dependent
public class AnnouncementSeeder {

  private static final int DEFAULT_ANNOUNCEMENT_COUNT = 15;
  private final AnnouncementRepository announcementRepository;
  private int announcementCount;

  @Inject
  AnnouncementSeeder(
      @Nonnull EntityManager em, @Nonnull AnnouncementRepository announcementRepository) {
    this.announcementRepository = announcementRepository;
  }

  private AnnouncementSeeder(Builder builder) {
    announcementRepository = builder.announcementRepository;
    announcementCount = builder.announcementCount;
  }

  public static @Nonnull Builder newBuilder(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new Builder(em, repositoryConfig);
  }

  public @Nonnull Set<Announcement> createAnnouncements(@Nonnull Set<Space> spaces) {
    final Faker faker = FakerFactory.fromInstancio();
    final Set<Announcement> announcements = new HashSet<>();
    for (Space space : spaces) {
      // create announcements
      final int count = faker.number().numberBetween(0, announcementCount);
      final Set<Announcement> spaceAnnouncements =
          AnnouncementGenerator.generateAnnouncements(space, ANNOUNCEMENT_MODEL, count);

      announcementRepository.addAll(spaceAnnouncements);
      announcements.addAll(spaceAnnouncements);
    }
    return announcements;
  }

  public static final class Builder {

    private final AnnouncementRepository announcementRepository;
    private int announcementCount = DEFAULT_ANNOUNCEMENT_COUNT;

    private Builder(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
      announcementRepository = RepositoryFactory.announcementRepository(em, repositoryConfig);
    }

    public Builder announcementCount(int announcementCount) {
      this.announcementCount = announcementCount;
      return this;
    }

    public AnnouncementSeeder build() {
      return new AnnouncementSeeder(this);
    }
  }
}
