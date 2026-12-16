/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.generators;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.core.application.dto.announcement.in.command.AnnouncementCreationCommand;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.AnnouncementEventPublisher;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.services.AnnouncementDomainService;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.AnnouncementModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.BinomialPointProcess;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.InstantUtils;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.ModelGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.TimeRange;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.distributions.TimeDistribution;

@ApplicationScoped
public class AnnouncementGenerator {

  // parameters
  private static final int ANNOUNCEMENTS_PER_SPACE_AVG = 25;
  private static final Duration DEFAULT_ANNOUNCEMENT_CREATION_DURATION =
      Duration.of(365, ChronoUnit.DAYS);

  // distributions
  private static final BiFunction<Space, Duration, BinomialPointProcess>
      ANNOUNCEMENT_CREATION_PROCESS =
          (space, duration) ->
              BinomialPointProcess.fromAverage(
                  Space.MAX_ANNOUNCEMENTS,
                  ANNOUNCEMENTS_PER_SPACE_AVG,
                  TimeRange.of(space.getCreatedAt(), duration));

  private final AnnouncementDomainService announcementDomainService;
  private final AnnouncementEventPublisher announcementEventPublisher;

  @Inject
  AnnouncementGenerator(
      @Nonnull AnnouncementDomainService announcementDomainService,
      @Nonnull AnnouncementEventPublisher announcementEventPublisher) {
    this.announcementDomainService = announcementDomainService;
    this.announcementEventPublisher = announcementEventPublisher;
  }

  public @Nonnull AnnouncementCreationCommand.Builder generateAnnouncementCreationCommand(
      @Nonnull Space space, @Nonnull AnnouncementModel announcementModel) {
    final ModelGenerator<AnnouncementModel> modelGenerator =
        ModelGenerator.fromModel(announcementModel);
    return AnnouncementCreationCommand.newBuilder()
        .spaceId(space.getSpaceId())
        .title(modelGenerator.generateField(AnnouncementModel::title))
        .message(modelGenerator.generateField(AnnouncementModel::message));
  }

  public @Nonnull Announcement generateAnnouncement(
      @Nonnull Space space, @Nonnull AnnouncementModel announcementModel) {
    return doGenerateAnnouncement(
        space,
        announcementModel,
        InstantUtils.randomBetween(
            TimeRange.of(space.getCreatedAt(), DEFAULT_ANNOUNCEMENT_CREATION_DURATION)));
  }

  public @Nonnull Set<Announcement> generateAnnouncements(
      @Nonnull Space space, @Nonnull AnnouncementModel announcementModel, int count) {
    return TimeDistribution.ofUniform(DEFAULT_ANNOUNCEMENT_CREATION_DURATION)
        .sampleInstants(space.getCreatedAt(), count)
        .map(createdAt -> doGenerateAnnouncement(space, announcementModel, createdAt))
        .collect(Collectors.toSet());
  }

  public @Nonnull Set<Announcement> generateAnnouncements(
      @Nonnull Space space,
      @Nonnull AnnouncementModel announcementModel,
      @Nonnull Duration duration) {
    return ANNOUNCEMENT_CREATION_PROCESS
        .apply(space, duration)
        .mapInstants(createdAt -> doGenerateAnnouncement(space, announcementModel, createdAt))
        .collect(Collectors.toSet());
  }

  public @Nonnull Set<Announcement> generateAnnouncements(
      @Nonnull Space space, @Nonnull AnnouncementModel announcementModel) {
    return ANNOUNCEMENT_CREATION_PROCESS
        .apply(space, DEFAULT_ANNOUNCEMENT_CREATION_DURATION)
        .mapInstants(createdAt -> doGenerateAnnouncement(space, announcementModel, createdAt))
        .collect(Collectors.toSet());
  }

  private @Nonnull Announcement doGenerateAnnouncement(
      @Nonnull Space space,
      @Nonnull AnnouncementModel announcementModel,
      @Nonnull Instant createdAt) {
    final ModelGenerator<AnnouncementModel> modelGenerator =
        ModelGenerator.fromModel(announcementModel);
    final Announcement announcement =
        announcementDomainService.createAnnouncement(
            space,
            modelGenerator.generateField(AnnouncementModel::title),
            modelGenerator.generateField(AnnouncementModel::message),
            createdAt);
    announcementEventPublisher.publish(announcement.extractDomainEvents());
    return announcement;
  }
}
