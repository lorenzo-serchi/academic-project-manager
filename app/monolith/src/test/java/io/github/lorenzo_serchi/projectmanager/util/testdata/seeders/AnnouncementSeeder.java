/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.AnnouncementGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.AnnouncementModel;

@ApplicationScoped
@Transactional
public class AnnouncementSeeder {

  private final AnnouncementGenerator announcementGenerator;
  private final SpaceSeeder spaceSeeder;

  @Inject
  AnnouncementSeeder(
      @Nonnull AnnouncementGenerator announcementGenerator, @Nonnull SpaceSeeder spaceSeeder) {
    this.announcementGenerator = announcementGenerator;
    this.spaceSeeder = spaceSeeder;
  }

  public @Nonnull Announcement createAnnouncement() {
    final Space space = spaceSeeder.createSpace();
    return announcementGenerator.generateAnnouncement(space, AnnouncementModel.ofDefault());
  }

  public @Nonnull Set<Announcement> createAnnouncements() {
    final Space space = spaceSeeder.createSpace();
    return announcementGenerator.generateAnnouncements(space, AnnouncementModel.ofDefault());
  }

  public @Nonnull Set<Announcement> createAnnouncementsBeforeCutoff(@Nonnull Instant cutoff) {
    final Space space = spaceSeeder.createSpaceBeforeCutoff(cutoff);
    return announcementGenerator.generateAnnouncements(
        space, AnnouncementModel.ofDefault(), Duration.between(space.getCreatedAt(), cutoff));
  }

  public @Nonnull Set<Announcement> createAnnouncementsAfterOrAtCutoff(@Nonnull Instant cutoff) {
    final Space space = spaceSeeder.createSpaceAfterOrAtCutoff(cutoff);
    return announcementGenerator.generateAnnouncements(space, AnnouncementModel.ofDefault());
  }

  public @Nonnull Set<Announcement> createAnnouncements(
      @Nonnull AnnouncementModel announcementModel) {
    final Space space = spaceSeeder.createSpace();
    return announcementGenerator.generateAnnouncements(space, announcementModel);
  }

  public @Nonnull Set<Announcement> createAnnouncements(@Nonnull Space space) {
    return announcementGenerator.generateAnnouncements(space, AnnouncementModel.ofDefault());
  }

  public @Nonnull Set<Announcement> createAnnouncements(
      @Nonnull Space space, @Nonnull AnnouncementModel announcementModel) {
    return announcementGenerator.generateAnnouncements(space, announcementModel);
  }

  public @Nonnull Set<Announcement> createAnnouncements(@Nonnull Space space, int count) {
    return announcementGenerator.generateAnnouncements(space, AnnouncementModel.ofDefault(), count);
  }
}
