/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.task.Task;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.team.Team;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.User;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.SpaceModel;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.AnnouncementSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.AssignmentSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.FaqSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.LabelSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.SpaceMemberSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.SpaceSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.TaskSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.TeamSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.seeders.UserSeeder;
import org.codeberg.lorenzosm.projectmanager.util.testdata.util.GenerationContext;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility class to populate a database.
 *
 * @see GenerationContext
 */
@ApplicationScoped
public class AppSeeder {

  private static final Logger log = LoggerFactory.getLogger(AppSeeder.class);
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

  @Transactional
  public void seedData() {
    // create users
    final Set<User> users = userSeeder.createUsers(seedConfiguration.usersCount());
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
    em.flush();

    final Set<Space> spaces = new HashSet<>();
    final Map<Space, Set<Task>> organizerCreatedTasksBySpace = new HashMap<>();

    // for each professor...
    for (User professor : professors) {
      // ... create unlocked spaces
      final Set<Space> professorSpaces =
          spaceSeeder.createSpaces(professor, SpaceModel.ofUnlocked());
      spaces.addAll(professorSpaces);
      em.flush();
      log.info("");
      log.info(
          "Initializing {} space(s) for professor {}.",
          professorSpaces.size(),
          professor.getUsername());

      // ... and populate them
      for (Space space : spaces) {
        log.info("");
        log.info("Initializing space '{}':", space.getName());
      for (Space space : professorSpaces) {

        final Set<Announcement> announcements = announcementSeeder.createAnnouncements(space);
        em.flush();
        log.info("{} announcement(s).", announcements.size());

        final Set<Label> labels = labelSeeder.createLabels(space);
        em.flush();
        log.info("{} label(s).", labels.size());

        final Set<Task> tasks = taskSeeder.createTasks(space.getOrganizer(), labels);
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
      }
    }

    // create space members
    final Map<Space, Set<SpaceMember>> membersBySpace =
        spaceMemberSeeder.createSpaceMembers(spaces, students);
    em.flush();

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

      // ... create teams
      final Set<Team> teams = teamSeeder.createTeams(spaceCandidates);
      em.flush();
      log.info(
          "{} team(s) ({} discoverable, {} hidden, {} verified).",
          teams.size(),
          teams.stream().filter(Team::isDiscoverable).count(),
          teams.stream().filter(team -> !team.isDiscoverable()).count(),
          teams.stream().filter(Team::isVerified).count());

      // TODO add some candidates to each team

      // ... create assignments
      final Set<Assignment> assignments =
          assignmentSeeder.createAssignments(
              organizerCreatedTasksBySpace.get(space), teams, spaceAdvisors);
      em.flush();
      log.info("{} assignment(s).", assignments.size());

      // TODO set assignment progress, add resources/topics/...end some/...

      // TODO at the end lock some of the spaces
    }
  }
}
