/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.announcement;

import static org.assertj.core.api.Assertions.assertThat;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.announcementIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.announcementIsCreatedAfterOrAt;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.announcementIsCreatedBefore;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.announcementIsTombstoned;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.announcementMessageContains;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.announcementTitleContains;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.spaceIdIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.userIsMemberOfTheSpaceOfTheAnnouncement;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementSpecification.userIsOrganizerOfTheSpaceOfTheAnnouncement;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.AnnouncementTitle;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.util.TestUtils;
import io.github.lorenzo_serchi.projectmanager.util.persistence.JpaRepositoryIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.AnnouncementModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.UserModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.AnnouncementSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceMemberSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.UserSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FakeInstant;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class JpaAnnouncementRepositoryIT extends JpaRepositoryIT {

  @Inject TransactionUtils txUtils;
  @Inject SpaceSeeder spaceSeeder;
  @Inject AnnouncementSeeder announcementSeeder;
  @Inject SpaceMemberSeeder spaceMemberSeeder;
  @Inject UserSeeder userSeeder;

  // SUT
  @Inject JpaAnnouncementRepository announcementRepository;

  @Test
  void finds_all_announcements_with_id_from_a_set() {
    // Given
    // target announcements
    final Set<Announcement> targetAnnouncements = announcementSeeder.createAnnouncements();

    // non target announcements
    announcementSeeder.createAnnouncements();

    // When
    final Set<Announcement> retrievedAnnouncements =
        txUtils.runInNewTransaction(() ->
            announcementRepository.loadAll(
                announcementIdIsIn(
                    targetAnnouncements.stream()
                        .map(Announcement::getAnnouncementId)
                        .collect(Collectors.toSet()))));

    // Then
    assertThat(retrievedAnnouncements).containsExactlyInAnyOrderElementsOf(targetAnnouncements);
  }

  @Test
  void finds_all_tombstoned_announcements() {
    // Given
    // tombstoned announcements
    final Set<Announcement> tombstonedAnnouncements =
        txUtils.runInNewTransaction(() -> {
          final Set<Announcement> targetAnnouncements = announcementSeeder.createAnnouncements();
          for (Announcement targetAnnouncement : targetAnnouncements) {
            targetAnnouncement.tombstone(FakeInstant.NOW);
          }
          return targetAnnouncements;
        });

    // non target announcements
    announcementSeeder.createAnnouncements();

    // When
    final Set<Announcement> retrievedAnnouncements =
        txUtils.runInNewTransaction(() ->
            announcementRepository.loadAll(
                announcementIsTombstoned(), EntityLoadStrategy.ofIncludingTombstoned()));

    // Then
    assertThat(retrievedAnnouncements).containsExactlyInAnyOrderElementsOf(tombstonedAnnouncements);
  }

  @Test
  void finds_all_announcements_with_title_containing_a_substring() {
    // Given
    // a substring
    final String substring = GenerationContext.ofDefault().faker().text().text(1, 10);

    // target announcements
    final Set<Announcement> targetAnnouncements =
        announcementSeeder.createAnnouncements(
            AnnouncementModel.newBuilder()
                .title(ctx ->
                    AnnouncementTitle.of(
                        TestUtils.insertSubstringWithRandomCapitalization(
                            AnnouncementModel.getDefaultTitle().generate(ctx).getText(),
                            substring,
                            ctx)))
                .build());

    // non target announcements
    announcementSeeder.createAnnouncements(
        AnnouncementModel.newBuilder()
            .title(ctx ->
                AnnouncementTitle.of(
                    Pattern.compile(Pattern.quote(substring), Pattern.CASE_INSENSITIVE)
                        .matcher(AnnouncementModel.getDefaultTitle().generate(ctx).getText())
                        .replaceAll("")))
            .build());

    // When
    final Set<Announcement> retrievedAnnouncements =
        txUtils.runInNewTransaction(
            () -> announcementRepository.loadAll(announcementTitleContains(substring)));

    // Then
    assertThat(retrievedAnnouncements).containsExactlyInAnyOrderElementsOf(targetAnnouncements);
  }

  @Test
  void finds_all_announcements_with_message_containing_a_substring() {
    // Given
    // a substring
    final String substring = GenerationContext.ofDefault().faker().text().text(1, 10);

    // target announcements
    final Set<Announcement> targetAnnouncements =
        announcementSeeder.createAnnouncements(
            AnnouncementModel.newBuilder()
                .message(ctx ->
                    AnnouncementMessage.of(
                        TestUtils.insertSubstringWithRandomCapitalization(
                            AnnouncementModel.getDefaultMessage().generate(ctx).getText(),
                            substring,
                            ctx)))
                .build());

    // non target announcements
    announcementSeeder.createAnnouncements(
        AnnouncementModel.newBuilder()
            .message(ctx ->
                AnnouncementMessage.of(
                    Pattern.compile(Pattern.quote(substring), Pattern.CASE_INSENSITIVE)
                        .matcher(AnnouncementModel.getDefaultMessage().generate(ctx).getText())
                        .replaceAll("")))
            .build());

    // When
    final Set<Announcement> retrievedAnnouncements =
        txUtils.runInNewTransaction(
            () -> announcementRepository.loadAll(announcementMessageContains(substring)));

    // Then
    assertThat(retrievedAnnouncements).containsExactlyInAnyOrderElementsOf(targetAnnouncements);
  }

  @Test
  void finds_all_announcements_created_before_a_cutoff() {
    // Given
    // a cutoff
    final Instant cutoff = InstantUtils.randomInPast();

    // announcements created before the cutoff
    final Set<Announcement> targetAnnouncements =
        announcementSeeder.createAnnouncementsBeforeCutoff(cutoff);

    // announcements created after or exactly at the cutoff
    announcementSeeder.createAnnouncementsAfterOrAtCutoff(cutoff);

    // When
    final Set<Announcement> retrievedAnnouncements =
        txUtils.runInNewTransaction(
            () -> announcementRepository.loadAll(announcementIsCreatedBefore(cutoff)));

    // Then
    assertThat(retrievedAnnouncements).containsExactlyInAnyOrderElementsOf(targetAnnouncements);
  }

  @Test
  void finds_all_announcements_created_after_or_at_a_cutoff() {
    // Given
    // a cutoff
    final Instant cutoff = InstantUtils.randomInPast();

    // announcements created after or exactly at the cutoff
    final Set<Announcement> targetAnnouncements =
        announcementSeeder.createAnnouncementsAfterOrAtCutoff(cutoff);

    // announcements created before the cutoff
    announcementSeeder.createAnnouncementsBeforeCutoff(cutoff);

    // When
    final Set<Announcement> retrievedAnnouncements =
        txUtils.runInNewTransaction(
            () -> announcementRepository.loadAll(announcementIsCreatedAfterOrAt(cutoff)));

    // Then
    assertThat(retrievedAnnouncements).containsExactlyInAnyOrderElementsOf(targetAnnouncements);
  }

  @Test
  void finds_all_announcements_in_a_space() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // announcements in the space
    final Set<Announcement> targetAnnouncements = announcementSeeder.createAnnouncements(space);

    // announcements not in the space
    announcementSeeder.createAnnouncements();

    // When
    final Set<Announcement> retrievedAnnouncements =
        txUtils.runInNewTransaction(
            () -> announcementRepository.loadAll(spaceIdIs(space.getSpaceId())));

    // Then
    assertThat(retrievedAnnouncements).containsExactlyInAnyOrderElementsOf(targetAnnouncements);
  }

  @Test
  void finds_all_announcements_in_spaces_where_a_student_is_a_member() {
    // Given
    // a student
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());

    // spaces
    final Set<Space> spaces = spaceSeeder.createSpaces(SpaceModel.ofJoinable());

    // announcements in the spaces
    final Set<Announcement> targetAnnouncements =
        spaces.stream()
            .map(space -> announcementSeeder.createAnnouncements(space))
            .flatMap(Set::stream)
            .collect(Collectors.toSet());

    // the student joins the spaces
    spaceMemberSeeder.createSpaceMembers(spaces, student);

    // other announcements exist in other spaces
    announcementSeeder.createAnnouncements();

    // When
    final Set<Announcement> retrievedAnnouncements =
        txUtils.runInNewTransaction(() ->
            announcementRepository.loadAll(
                userIsMemberOfTheSpaceOfTheAnnouncement(student.getUserId())));

    // Then
    assertThat(retrievedAnnouncements).containsExactlyInAnyOrderElementsOf(targetAnnouncements);
  }

  @Test
  void finds_all_announcements_in_spaces_where_a_professor_is_the_organizer() {
    // Given
    // a professor
    final User professor = userSeeder.createUser(UserModel.ofVerifiedProfessor());

    // spaces
    final Set<Space> spaces = spaceSeeder.createSpaces(professor);

    // announcements in the spaces
    final Set<Announcement> targetAnnouncements =
        spaces.stream()
            .map(space -> announcementSeeder.createAnnouncements(space))
            .flatMap(Set::stream)
            .collect(Collectors.toSet());

    // other announcements exist in other spaces
    announcementSeeder.createAnnouncements();

    // When
    final Set<Announcement> retrievedAnnouncements =
        txUtils.runInNewTransaction(() ->
            announcementRepository.loadAll(
                userIsOrganizerOfTheSpaceOfTheAnnouncement(professor.getUserId())));

    // Then
    assertThat(retrievedAnnouncements).containsExactlyInAnyOrderElementsOf(targetAnnouncements);
  }
}
