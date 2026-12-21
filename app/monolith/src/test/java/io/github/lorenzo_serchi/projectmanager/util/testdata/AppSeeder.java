/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.announcement.Announcement;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.Assignment;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacemember.SpaceMember;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.task.Task;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.team.Team;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.AnnouncementSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.AssignmentSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.FaqSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.LabelSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceMemberSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.TaskSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.TeamSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.UserSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility class to populate a database.
 *
 * @see GenerationContext
 */
@QuarkusTest
public class AppSeeder {

  private static final Logger log = LoggerFactory.getLogger(AppSeeder.class);
  private final TransactionUtils transactionUtils;
  private final EntityManager em;
  private final SeedConfiguration seedConfiguration;
  private final AnnouncementSeeder announcementSeeder;
  private final AssignmentSeeder assignmentSeeder;
  private final FaqSeeder faqSeeder;
  private final LabelSeeder labelSeeder;
  private final SpaceMemberSeeder spaceMemberSeeder;
  private final SpaceSeeder spaceSeeder;
  private final TaskSeeder taskSeeder;
  private final TeamSeeder teamSeeder;
  private final UserSeeder userSeeder;

  @Inject
  AppSeeder(
      @Nonnull TransactionUtils transactionUtils,
      @Nonnull EntityManager em,
      @Nonnull @ConfigProperties SeedConfiguration seedConfiguration,
      @Nonnull AnnouncementSeeder announcementSeeder,
      @Nonnull AssignmentSeeder assignmentSeeder,
      @Nonnull FaqSeeder faqSeeder,
      @Nonnull LabelSeeder labelSeeder,
      @Nonnull SpaceMemberSeeder spaceMemberSeeder,
      @Nonnull SpaceSeeder spaceSeeder,
      @Nonnull TaskSeeder taskSeeder,
      @Nonnull TeamSeeder teamSeeder,
      @Nonnull UserSeeder userSeeder) {
    this.transactionUtils = transactionUtils;
    this.em = em;
    this.seedConfiguration = seedConfiguration;
    this.announcementSeeder = announcementSeeder;
    this.assignmentSeeder = assignmentSeeder;
    this.faqSeeder = faqSeeder;
    this.labelSeeder = labelSeeder;
    this.spaceMemberSeeder = spaceMemberSeeder;
    this.spaceSeeder = spaceSeeder;
    this.taskSeeder = taskSeeder;
    this.teamSeeder = teamSeeder;
    this.userSeeder = userSeeder;
  }

  // FIXME [test] automate this
  // To run the seeder:
  // - set the seed in GenerationContext#DEFAULT_SEED
  // - comment the following @Disabled annotation
  // - in application.yml make sure to comment out the regular configuration
  // - run './mvnw clean test -Papp-seeder -Dtest=AppSeeder#seedData'

  @Disabled("Enable this test to seed data")
  @Test
  public void seedData() {
    // create users
    final Set<User> users =
        transactionUtils.runInNewTransaction(
            () -> userSeeder.createUsers(seedConfiguration.usersCount()));
    final Set<User> professors =
        users.stream().filter(User::isProfessor).collect(Collectors.toSet());
    final Set<User> students = users.stream().filter(User::isStudent).collect(Collectors.toSet());
    final Set<User> admins = users.stream().filter(User::isAdmin).collect(Collectors.toSet());
    log.info(
        "Generated {} users ({} professor(s), {} student(s), {} admin(s))",
        users.size(),
        professors.size(),
        students.size(),
        admins.size());

    final Set<Space> spaces = new HashSet<>();
    final Map<Space, Set<Task>> organizerCreatedTasksBySpace = new HashMap<>();

    // for each professor...
    for (User professor : professors) {
      // ... create unlocked spaces
      final Set<Space> professorSpaces =
          transactionUtils.runInNewTransaction(
              () -> spaceSeeder.createSpaces(professor, SpaceModel.ofUnlocked()));
      spaces.addAll(professorSpaces);
      log.info("");
      log.info(
          "Initializing {} space(s) for professor {}.",
          professorSpaces.size(),
          professor.getUsername());

      // ... and populate them
      for (Space space : professorSpaces) {
        transactionUtils.runInNewTransaction(() -> {
          log.info("");
          log.info("Initializing space '{}':", space.getName());

          final Set<Announcement> announcements = announcementSeeder.createAnnouncements(space);
          em.flush();
          log.info("{} announcement(s).", announcements.size());

          final Set<Label> labels = labelSeeder.createLabels(space);
          em.flush();
          log.info("{} label(s).", labels.size());

          final Set<Task> tasks = taskSeeder.createPopulatedTasks(space.getOrganizer(), labels);
          organizerCreatedTasksBySpace.put(space, tasks);
          em.flush();
          log.info(
              "{} organizer-created task(s) ({} drafted, {} available).",
              tasks.size(),
              tasks.stream().filter(Task::isDrafted).count(),
              tasks.stream().filter(Task::isAvailable).count());

          final Set<Faq> faqs = faqSeeder.createFaqs(space, labels);
          em.flush();
          log.info(
              "{} FAQ(s) ({} drafted, {} visible).",
              faqs.size(),
              faqs.stream().filter(Faq::isDrafted).count(),
              faqs.stream().filter(faq -> !faq.isDrafted()).count());
        });
      }
    }

    // create space members
    final Map<Space, Set<SpaceMember>> membersBySpace =
        transactionUtils.runInNewTransaction(
            () -> spaceMemberSeeder.createSpaceMembers(spaces, students));

    // for each space...
    for (Space space : spaces) {
      final Set<SpaceMember> spaceCandidates =
          membersBySpace.get(space).stream()
              .filter(SpaceMember::isCandidate)
              .collect(Collectors.toSet());
      final Set<SpaceMember> spaceAdvisors =
          membersBySpace.get(space).stream()
              .filter(SpaceMember::isAdvisor)
              .collect(Collectors.toSet());
      log.info("");
      log.info("Populating space {}:", space.getName());
      log.info(
          "{} space member(s) ({} candidate(s), {} advisor(s)).",
          membersBySpace.get(space).size(),
          spaceCandidates.size(),
          spaceAdvisors.size());

      transactionUtils.runInNewTransaction(() -> {
        // ... create teams
        final Set<Team> teams = teamSeeder.createTeamsFromCandidates(spaceCandidates);
        em.flush();
        log.info(
            "{} team(s) ({} discoverable, {} hidden, {} verified).",
            teams.size(),
            teams.stream().filter(Team::isDiscoverable).count(),
            teams.stream().filter(team -> !team.isDiscoverable()).count(),
            teams.stream().filter(Team::isVerified).count());

        // TODO [test] add some candidates to each team

        // ... create assignments
        final Set<Assignment> assignments =
            assignmentSeeder.createAssignments(
                organizerCreatedTasksBySpace.get(space), teams, spaceAdvisors);
        em.flush();
        log.info("{} assignment(s).", assignments.size());

        // TODO [test] set assignment progress, add resources/topics/...end some/...

        // TODO [test] at the end lock some of the spaces
      });
    }
  }
}
