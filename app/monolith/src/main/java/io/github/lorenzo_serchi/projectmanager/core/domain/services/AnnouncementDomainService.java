/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.DomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;

@ApplicationScoped
public class AnnouncementDomainService {

  // Domain Assertions
  /**
   * <strong>Performance note</strong>: {@code space} is expected to be loaded with its {@link
   * SpaceStatisticType#ANNOUNCEMENTS ANNOUNCEMENTS} statistic.
   */
  private static final DomainAssertion<Space> announcementCreation =
      (space, runner) ->
          SpaceStatisticType.statisticIncrease.runWith(
              space, SpaceStatisticType.ANNOUNCEMENTS, runner);

  private final SpaceStatisticRepository spaceStatisticRepository;
  private final AnnouncementRepository announcementRepository;

  @Inject
  public AnnouncementDomainService(
      @Nonnull SpaceStatisticRepository spaceStatisticRepository,
      @Nonnull AnnouncementRepository announcementRepository) {
    this.spaceStatisticRepository = spaceStatisticRepository;
    this.announcementRepository = announcementRepository;
  }

  /**
   * <strong>Performance note</strong>: {@code space} is expected to be loaded with its {@link
   * SpaceStatisticType#ANNOUNCEMENTS ANNOUNCEMENTS} statistic.
   */
  public @Nonnull Announcement createAnnouncement(
      @Nonnull Space space,
      @Nonnull AnnouncementTitle title,
      @Nonnull AnnouncementMessage message,
      @Nonnull Instant now) {
    announcementCreation.assertFor(space);
    final Announcement announcement =
        AnnouncementFactory.initializeAnnouncement(space, title, message, now);
    announcementRepository.add(announcement);
    spaceStatisticRepository.onAnnouncementEvents(space, announcement.getDomainEvents());
    return announcement;
  }

  /**
   * <strong>Performance note</strong>: {@code announcement} is expected to be loaded with its
   * {@code space}.
   */
  public void tombstoneAnnouncement(@Nonnull Announcement announcement, @Nonnull Instant now) {
    if (announcement.tombstone(now)) {
      spaceStatisticRepository.onAnnouncementEvents(
          announcement.getSpace(), announcement.getDomainEvents());
    }
  }

  /**
   * <strong>Performance note</strong>: {@code space} is expected to be loaded with its {@link
   * SpaceStatisticType#ANNOUNCEMENTS ANNOUNCEMENTS} statistic.
   */
  public @Nonnull DomainCapability canCreateAnnouncement(@Nonnull Space space) {
    return DomainCapability.fromDomainAssertion(announcementCreation, space);
  }

  public void changeAnnouncementTitle(
      @Nonnull Announcement announcement, @Nonnull AnnouncementTitle title, @Nonnull Instant now) {
    announcement.changeTitle(title, now);
  }

  public void changeAnnouncementMessage(
      @Nonnull Announcement announcement,
      @Nonnull AnnouncementMessage message,
      @Nonnull Instant now) {
    announcement.changeMessage(message, now);
  }

  public @Nonnull DomainCapability canChangeAnnouncementTitle(@Nonnull Announcement announcement) {
    return DomainCapability.fromDomainAssertion(Announcement.titleChange, announcement);
  }

  public @Nonnull DomainCapability canChangeAnnouncementMessage(
      @Nonnull Announcement announcement) {
    return DomainCapability.fromDomainAssertion(Announcement.messageChange, announcement);
  }

  public @Nonnull DomainCapability canTombstone(@Nonnull Announcement announcement) {
    return DomainCapability.fromDomainAssertion(Announcement.tombstoning, announcement);
  }
}
