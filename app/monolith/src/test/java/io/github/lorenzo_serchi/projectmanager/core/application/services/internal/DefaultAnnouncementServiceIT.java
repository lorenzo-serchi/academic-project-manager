/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.application.services.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.announcementIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.announcementIsTombstoned;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.Clock;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy.Loading;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.command.AnnouncementCreationCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.command.AnnouncementUpdateCommand;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.in.query.AnnouncementFetchOptions;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.announcement.out.AnnouncementDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement.AnnouncementLoadableField;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.exceptions.SpaceException.SpaceError;
import io.github.lorenzo_serchi.projectmanager.util.ApplicationServiceIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.generators.AnnouncementGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.AnnouncementModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.AnnouncementSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.ModelGenerator;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class DefaultAnnouncementServiceIT extends ApplicationServiceIT {

  private static final int SPACE_MAX_ANNOUNCEMENTS = 200;

  @Inject TransactionUtils txUtils;
  @Inject Clock clock;
  @Inject SpaceSeeder spaceSeeder;
  @Inject AnnouncementSeeder announcementSeeder;
  @Inject AnnouncementGenerator announcementGenerator;
  @Inject AnnouncementRepository announcementRepository;

  // SUT
  @Inject DefaultAnnouncementService announcementService;

  @Test
  void successfully_creates_an_announcement() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // a valid announcement creation command
    final AnnouncementCreationCommand announcementCreationCmd =
        announcementGenerator
            .generateAnnouncementCreationCommand(space, AnnouncementModel.ofDefault())
            .build();

    // When
    final AnnouncementDto createdAnnouncement =
        announcementService.createAnnouncement(
            announcementCreationCmd, AnnouncementFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                announcementRepository.loadById(
                    AnnouncementIdExt.of(createdAnnouncement.id()),
                    Loading.with(AnnouncementLoadableField.SPACE).build())))
        .hasValueSatisfying(announcement -> {
          assertThat(announcement.getSpace().getSpaceId())
              .isEqualTo(announcementCreationCmd.spaceId());
          assertThat(announcement.getTitle()).isEqualTo(announcementCreationCmd.title());
          assertThat(announcement.getMessage()).isEqualTo(announcementCreationCmd.message());
        });
  }

  @Test
  void
      creates_an_announcement_only_if_the_space_has_not_reached_its_maximum_allowed_announcements() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // SPACE_MAX_ANNOUNCEMENTS announcements in the space
    announcementSeeder.createAnnouncements(space, SPACE_MAX_ANNOUNCEMENTS);

    // a valid announcement creation command
    final AnnouncementCreationCommand announcementCreationCmd =
        announcementGenerator
            .generateAnnouncementCreationCommand(space, AnnouncementModel.ofDefault())
            .build();

    // Then
    assertThatThrownBy(() ->
            announcementService.createAnnouncement(
                announcementCreationCmd, AnnouncementFetchOptions.ofDefault()))
        .isInstanceOfSatisfying(
            SpaceException.class,
            e -> assertThat(e.domainError()).isEqualTo(SpaceError.ANNOUNCEMENTS_LIMIT_REACHED));
  }

  @Test
  void successfully_changes_the_announcement_title() {
    // Given
    // an announcement
    final Announcement announcement = announcementSeeder.createAnnouncement();

    // a valid command that updates the announcement's title
    final AnnouncementUpdateCommand updateCmd =
        AnnouncementUpdateCommand.newBuilder(announcement.getAnnouncementId())
            .title(
                ModelGenerator.fromModel(AnnouncementModel.ofDefault())
                    .generateField(AnnouncementModel::title))
            .build();

    // When
    announcementService.updateAnnouncement(updateCmd, AnnouncementFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> announcementRepository.loadById(announcement.getAnnouncementId())))
        .hasValueSatisfying(updatedAnnouncement -> {
          assertThat(updatedAnnouncement.getTitle()).isEqualTo(updateCmd.title().get());
          assertThat(updatedAnnouncement.getModifiedAt()).isEqualTo(clock.instant());
        });
  }

  @Test
  void successfully_changes_the_announcement_message() {
    // Given
    // an announcement
    final Announcement announcement = announcementSeeder.createAnnouncement();

    // a valid command that updates the announcement's message
    final AnnouncementUpdateCommand updateCmd =
        AnnouncementUpdateCommand.newBuilder(announcement.getAnnouncementId())
            .message(
                ModelGenerator.fromModel(AnnouncementModel.ofDefault())
                    .generateField(AnnouncementModel::message))
            .build();

    // When
    announcementService.updateAnnouncement(updateCmd, AnnouncementFetchOptions.ofDefault());

    // Then
    assertThat(
            txUtils.runInNewTransaction(
                () -> announcementRepository.loadById(announcement.getAnnouncementId())))
        .hasValueSatisfying(updatedAnnouncement -> {
          assertThat(updatedAnnouncement.getMessage()).isEqualTo(updateCmd.message().get());
          assertThat(updatedAnnouncement.getModifiedAt()).isEqualTo(clock.instant());
        });
  }

  @Test
  void successfully_tombstones_the_announcement() {
    // Given
    // an announcement
    final Announcement announcement = announcementSeeder.createAnnouncement();

    // When
    announcementService.tombstoneAnnouncement(announcement.getAnnouncementId());

    // Then
    assertThat(
            txUtils.runInNewTransaction(() ->
                announcementRepository.loadBy(
                    announcementIdIs(announcement.getAnnouncementId())
                        .and(announcementIsTombstoned()))))
        .isNotNull();
  }
}
