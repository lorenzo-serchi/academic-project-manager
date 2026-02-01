/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.seeders;

import static org.codeberg.lorenzosm.testsupport.testdata.InstantUtils.randomAfterOrAt;
import static org.codeberg.lorenzosm.testsupport.testdata.InstantUtils.randomBefore;
import static org.codeberg.lorenzosm.testsupport.testdata.models.SpaceModels.SPACE_MODEL;
import static org.codeberg.lorenzosm.testsupport.testdata.models.UserModels.PROFESSOR_MODEL;
import static org.instancio.Select.field;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceRepository;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceRole;
import org.codeberg.lorenzosm.core.domain.model.team.Team;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.testsupport.factories.RepositoryFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.SpaceGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.SpaceMemberGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.UserGenerator;
import org.instancio.Instancio;
import org.instancio.Model;
import org.instancio.junit.InstancioExtension;

/**
 * Utility class to create spaces. Requires a transaction to be active.
 *
 * <p><Strong>Warning:</Strong> The generation is based on the random seed set by Instancio. For
 * reproducibility during JUnit tests it is suggested to use this alongside Instancio's JUnit
 * extension: {@link InstancioExtension}.
 */
@Dependent
public class SpaceSeeder {

  private static final int DEFAULT_SPACE_COUNT = 5;
  private final UserSeeder userSeeder;
  private final TeamSeeder teamSeeder;
  private final TaskSeeder taskSeeder;
  private final LabelSeeder labelSeeder;
  private final AnnouncementSeeder announcementSeeder;
  private final FaqSeeder faqSeeder;
  private final SpaceRepository spaceRepository;
  private final SpaceMemberSeeder spaceMemberSeeder;
  private int spaceCount;

  @Inject
  SpaceSeeder(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    this(newBuilder(em, repositoryConfig));
  }

  private SpaceSeeder(@Nonnull Builder builder) {
    this.userSeeder = builder.userSeeder;
    this.teamSeeder = builder.teamSeeder;
    this.taskSeeder = builder.taskSeeder;
    this.labelSeeder = builder.labelSeeder;
    this.announcementSeeder = builder.announcementSeeder;
    this.faqSeeder = builder.faqSeeder;
    this.spaceMemberSeeder = builder.spaceMemberSeeder;
    this.spaceRepository = builder.spaceRepository;
    this.spaceCount = builder.spaceCount;
  }

  public static Builder newBuilder(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new Builder(em, repositoryConfig);
  }

  public static SpaceSeeder ofDefault(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new Builder(em, repositoryConfig).build();
  }

  public int getSpaceCount() {
    return spaceCount;
  }

  public void setSpaceCount(int spaceCount) {
    this.spaceCount = spaceCount;
  }

  /**
   * Creates (and persists) spaces populated with members, and adds the given {@code student} to
   * each of them (with either candidate or advisor role).
   */
  public Set<Space> createPopulatedSpacesAndAdd(@Nonnull User student) {
    // create pre-populated spaces
    final Set<Space> spaces = createPopulatedSpacesBeforeCutoff(student.getCreatedAt());

    // add the student to each of the created spaces, with either advisor or candidate role
    spaceMemberSeeder.createSpaceMembers(spaces, student);

    return spaces;
  }

  /**
   * Creates (and persists) spaces populated with members (alongside the corresponding users), based
   * on the {@code spaceModel}.
   */
  public Set<Space> createPopulatedSpaces(@Nonnull Model<Space> spaceModel) {
    return createPopulatedSpacesBeforeCutoff(spaceModel, Instant.now());
  }

  /** Creates (and persists) spaces populated with members (alongside the corresponding users). */
  public Set<Space> createPopulatedSpaces() {
    return createPopulatedSpacesBeforeCutoff(Instant.now());
  }

  /**
   * Creates (and persists) spaces from the given {@code spaceModel}, all populated with members
   * (alongside the corresponding users) and created before a given {@code cutoff} date.
   */
  public Set<Space> createPopulatedSpacesBeforeCutoff(
      @Nonnull Model<Space> spaceModel, @Nonnull Instant cutoff) {
    final Set<Space> spaces = createSpacesBeforeCutoff(spaceModel, cutoff);

    // populate the spaces with random advisors or candidates
    final Set<SpaceMember> spaceMembers = spaceMemberSeeder.createSpaceMembers(spaces);

    // add some labels
    final Set<Label> labels = labelSeeder.createLabels(spaces);

    // add some announcements
    announcementSeeder.createAnnouncements(spaces);

    // add some faqs
    faqSeeder.createFaqs(spaces, labels);

    // add some teams
    final Set<Space> unlockedSpaces =
        spaces.stream().filter(s -> !s.isLocked()).collect(Collectors.toSet());
    final Set<SpaceMember> candidates =
        spaceMembers.stream()
            .filter(s -> s.getRole() == SpaceRole.CANDIDATE)
            .collect(Collectors.toSet());
    final Set<Team> teams = teamSeeder.createTeams(unlockedSpaces, candidates);

    // add some tasks and assign some of them
    final Set<SpaceMember> advisors =
        spaceMembers.stream()
            .filter(s -> s.getRole() == SpaceRole.ADVISOR)
            .collect(Collectors.toSet());
    taskSeeder.createTasks(spaces, teams, advisors, labels);

    return spaces;
  }

  public Set<Space> createPopulatedSpacesBeforeCutoff(@Nonnull Instant cutoff) {
    return createPopulatedSpacesBeforeCutoff(SPACE_MODEL, cutoff);
  }

  /**
   * Creates (and persists) a space from the given model (alongside its organizer and corresponding
   * user).
   */
  public Space createSpace(@Nonnull Model<Space> spaceModel) {
    final Space space = SpaceGenerator.generateSpace(spaceModel);
    createAndSetOrganizer(Set.of(space));
    spaceRepository.add(space);
    return space;
  }

  /** Creates (and persists) a space (alongside its organizer and corresponding user). */
  public Space createSpace() {
    final Space space = SpaceGenerator.generateSpace();
    createAndSetOrganizer(Set.of(space));
    spaceRepository.add(space);
    return space;
  }

  /**
   * Creates (and persists) spaces (alongside the organizers and corresponding users) from the given
   * {@code spaceModel}.
   */
  public Set<Space> createSpaces(@Nonnull Model<Space> spaceModel) {
    return createSpacesBeforeCutoff(spaceModel, Instant.now());
  }

  public Set<Space> createSpaces() {
    return createSpacesBeforeCutoff(SPACE_MODEL, Instant.now());
  }

  /**
   * Creates (and persists) spaces from teh given {@code spaceModel} and with the given
   * {@code professor} as organizer.
   */
  public Set<Space> createSpacesForProfessor(
      @Nonnull Model<Space> spaceModel, @Nonnull User professor) {
    final Set<Space> spaces = SpaceGenerator.generateSpaces(spaceModel, professor, spaceCount);
    createAndSetOrganizer(spaces, professor);

    spaceRepository.addAll(spaces);

    return spaces;
  }

  /** Creates (and persists) spaces with the given {@code professor} as organizer. */
  public Set<Space> createSpacesForProfessor(@Nonnull User professor) {
    return createSpacesForProfessor(SPACE_MODEL, professor);
  }

  /**
   * Creates (and persists) spaces with creation date after or at a given {@code cutoff} date,
   * alongside the corresponding organizers (and associated professors) for each space.
   */
  public Set<Space> createSpacesAfterOrAtCutoff(@Nonnull Instant cutoff) {
    final Model<Space> spaceModel = Instancio.of(SPACE_MODEL)
        .supply(field(Space::getCreatedAt), random -> randomAfterOrAt(cutoff))
        .toModel();
    final User professor = UserGenerator.generateUser(PROFESSOR_MODEL);
    final Set<Space> spaces =
        SpaceGenerator.generateSpacesAfterOrAtCutoff(spaceModel, professor, spaceCount, cutoff);
    createAndSetOrganizer(spaces);

    spaceRepository.addAll(spaces);

    return spaces;
  }

  public Set<Space> createSpacesBeforeCutoff(@Nonnull Instant cutoff) {
    return createSpacesBeforeCutoff(SPACE_MODEL, cutoff);
  }

  /**
   * Creates (and persists) spaces from the given {@code spaceModel}, with creation date before a
   * given {@code cutoff} date. Also creates the corresponding organizer (and professor) for each
   * space.
   */
  public Set<Space> createSpacesBeforeCutoff(
      @Nonnull Model<Space> spaceModel, @Nonnull Instant cutoff) {
    final User professor = UserGenerator.generateUser(
        Instancio.of(PROFESSOR_MODEL)
            .supply(field(User::getCreatedAt), () -> randomBefore(cutoff))
            .toModel());
    final Set<Space> spaces =
        SpaceGenerator.generateSpacesBeforeCutoff(spaceModel, professor, spaceCount, cutoff);

    createAndSetOrganizer(spaces);

    spaceRepository.addAll(spaces);

    return spaces;
  }

  /**
   * Creates (and persists) professors and creates (does not persist) the corresponding space
   * organizers for each of the given {@code spaces}, and assigns the organizer to the space.
   */
  private void createAndSetOrganizer(@Nonnull Set<Space> spaces) {
    for (Space space : spaces) {
      final User professor = userSeeder.createProfessorBeforeCutoff(space.getCreatedAt());
      createAndSetOrganizer(space, professor);
    }
  }

  /** Creates an organizer for each of the given {@code spaces} from the given {@code professor}. */
  private void createAndSetOrganizer(@Nonnull Set<Space> spaces, @Nonnull User professor) {
    for (Space space : spaces) {
      createAndSetOrganizer(space, professor);
    }
  }

  /** Creates an organizer from the given {@code space} and {@code professor}. */
  private void createAndSetOrganizer(@Nonnull Space space, @Nonnull User professor) {
    final SpaceMember organizer = SpaceMemberGenerator.generateOrganizer(space, professor);
    space.setOrganizer(organizer);
  }

  public static final class Builder {

    private final UserSeeder userSeeder;
    private final TeamSeeder teamSeeder;
    private final TaskSeeder taskSeeder;
    private final LabelSeeder labelSeeder;
    private final AnnouncementSeeder announcementSeeder;
    private final FaqSeeder faqSeeder;
    private final SpaceRepository spaceRepository;
    private final SpaceMemberSeeder spaceMemberSeeder;
    private int spaceCount = DEFAULT_SPACE_COUNT;

    private Builder(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
      userSeeder = UserSeeder.newBuilder(em, repositoryConfig).build();
      teamSeeder = TeamSeeder.newBuilder(em, repositoryConfig).build();
      taskSeeder = TaskSeeder.newBuilder(em, repositoryConfig).build();
      labelSeeder = LabelSeeder.newBuilder(em, repositoryConfig).build();
      announcementSeeder = AnnouncementSeeder.newBuilder(em, repositoryConfig).build();
      faqSeeder = FaqSeeder.newBuilder(em, repositoryConfig).build();
      spaceRepository = RepositoryFactory.spaceRepository(em, repositoryConfig);
      spaceMemberSeeder = SpaceMemberSeeder.newBuilder(em, repositoryConfig).build();
    }

    public Builder spaceCount(int spaceCount) {
      this.spaceCount = spaceCount;
      return this;
    }

    public SpaceSeeder build() {
      return new SpaceSeeder(this);
    }
  }
}
