/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.persistence.space;

import static org.assertj.core.api.Assertions.assertThat;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceIdIsIn;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceIsCreatedAfterOrAt;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceIsCreatedBefore;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceIsDiscoverable;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceIsLocked;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceIsNotDiscoverable;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.spaceNameContains;
import static org.codeberg.lorenzosm.core.application.dto.space.in.SpaceSpecification.userIsMemberOfTheSpace;
import static org.codeberg.lorenzosm.testsupport.testdata.InstantUtils.randomBefore;
import static org.codeberg.lorenzosm.testsupport.testdata.models.SpaceModels.DISCOVERABLE_SPACE_MODEL;
import static org.codeberg.lorenzosm.testsupport.testdata.models.SpaceModels.HIDDEN_SPACE_MODEL;
import static org.codeberg.lorenzosm.testsupport.testdata.models.SpaceModels.SPACE_MODEL;
import static org.instancio.Select.field;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.datafaker.Faker;
import org.codeberg.lorenzosm.common.application.dto.in.Query;
import org.codeberg.lorenzosm.common.application.dto.in.Specification;
import org.codeberg.lorenzosm.common.application.dto.in.SpecificationBuilder;
import org.codeberg.lorenzosm.core.application.dto.space.in.SpaceCursor;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceSummaryDto;
import org.codeberg.lorenzosm.core.application.services.space.internal.SpaceEntityDto;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceName;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.testsupport.factories.RepositoryFactory;
import org.codeberg.lorenzosm.testsupport.persistence.JpaRepositoryTest;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.space.SpaceNameGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.seeders.SpaceSeeder;
import org.codeberg.lorenzosm.testsupport.testdata.seeders.UserSeeder;
import org.instancio.Instancio;
import org.instancio.Model;
import org.instancio.junit.InstancioExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(InstancioExtension.class)
class JpaSpaceRepositoryTest extends JpaRepositoryTest {

  private static final int SPACE_COUNT = 10;
  private static final int SPACE_MEMBER_COUNT = 5;
  private SpaceSeeder spaceSeeder;
  private UserSeeder userSeeder;
  private JpaSpaceRepository spaceRepository;

  /** Inserts a {@code substring} in the space's name. */
  private static String insertSubstring(@Nonnull String original, @Nonnull String substring) {
    final Faker faker = FakerFactory.fromInstancio();
    final int startIndex = faker.random().nextInt(0, original.length() - substring.length());
    final int endIndex = startIndex + substring.length();
    return new StringBuilder(original).replace(startIndex, endIndex, substring).toString();
  }

  /** Asserts equality of sets of persisted and retrieved spaces based on their identifiers. */
  private static void assertEqualSpaces(
      @Nonnull Set<Space> targetSpaces, @Nonnull List<SpaceEntityDto> retrievedSpaces) {
    final List<SpaceId> targetIds = targetSpaces.stream().map(Space::getSpaceId).toList();
    final List<SpaceId> retrievedIds =
        retrievedSpaces.stream().map(SpaceEntityDto::spaceId).toList();
    assertThat(retrievedIds)
        .hasSize(targetIds.size())
        .containsExactlyInAnyOrderElementsOf(targetIds);
  }

  @Override
  protected void init() {
    spaceSeeder = SpaceSeeder.newBuilder(em, repositoryConfig).spaceCount(SPACE_COUNT).build();
    userSeeder = UserSeeder.newBuilder(em, repositoryConfig).build();
    spaceRepository = RepositoryFactory.jpaSpaceRepository(em, repositoryConfig);
  }

  @Test
  void finds_all_spaces_with_id_from_a_set() {
    // create spaces and use their ids as the target
    Set<Space> targetSpaces = spaceSeeder.createSpaces();
    Set<SpaceId> spaceIds = new HashSet<>();
    for (Space space : targetSpaces) {
      spaceIds.add(space.getSpaceId());
    }

    // create more spaces
    spaceSeeder.createSpaces();

    Query<Space, SpaceCursor> query =
        Query.newBuilder(new SpaceCursor())
            .filter(spaceIdIsIn(spaceIds))
            .limit(targetSpaces.size() * 2)
            .build();
    List<SpaceEntityDto> retrievedSpaces =
        spaceRepository
            .findAll(
                query,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_HEADLINE_MAX_WORDS,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_CUTOFF)
            .getData();

    assertEqualSpaces(targetSpaces, retrievedSpaces);
  }

  @Test
  void finds_all_spaces_with_name_containing_a_substring() {
    Faker faker = FakerFactory.fromInstancio();

    // create spaces containing a substring
    String substring = faker.text().text(1, 10);
    final Model<Space> targetSpaceModel =
        Instancio.of(SPACE_MODEL)
            .supply(
                field(Space::getName),
                random -> {
                  final var nameGenerator = new SpaceNameGenerator();
                  final SpaceName name = nameGenerator.generate(random);
                  final String modifiedName = insertSubstring(name.getText(), substring);
                  return SpaceName.of(modifiedName);
                })
            .toModel();
    Set<Space> targetSpaces = spaceSeeder.createSpaces(targetSpaceModel);

    // create spaces not containing the substring
    final Pattern caseInsensitiveSubstring =
        Pattern.compile(Pattern.quote(substring), Pattern.CASE_INSENSITIVE);
    final Model<Space> nonTargetSpaceModel =
        Instancio.of(SPACE_MODEL)
            .supply(
                field(Space::getName),
                random -> {
                  final var nameGenerator = new SpaceNameGenerator();
                  final SpaceName name = nameGenerator.generate(random);
                  final String modifiedName =
                      caseInsensitiveSubstring.matcher(name.getText()).replaceAll("");
                  return SpaceName.of(modifiedName);
                })
            .toModel();
    spaceSeeder.createSpaces(nonTargetSpaceModel);

    Query<Space, SpaceCursor> query =
        Query.newBuilder(new SpaceCursor())
            .filter(spaceNameContains(substring))
            .limit(targetSpaces.size() * 2)
            .build();
    List<SpaceEntityDto> retrievedSpaces =
        spaceRepository
            .findAll(
                query,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_HEADLINE_MAX_WORDS,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_CUTOFF)
            .getData();

    assertEqualSpaces(targetSpaces, retrievedSpaces);
  }

  @Test
  void finds_all_spaces_created_before_a_date() {
    final Instant cutoff = randomBefore(Instant.now());

    // creates spaces with creation date before a certain another one
    Set<Space> targetSpaces = spaceSeeder.createSpacesBeforeCutoff(cutoff);

    // creates spaces with creation date after or exactly at a certain other one
    spaceSeeder.createSpacesAfterOrAtCutoff(cutoff);

    Query<Space, SpaceCursor> query =
        Query.newBuilder(new SpaceCursor())
            .filter(spaceIsCreatedBefore(cutoff))
            .limit(targetSpaces.size() * 2)
            .build();
    List<SpaceEntityDto> retrievedSpaces =
        spaceRepository
            .findAll(
                query,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_HEADLINE_MAX_WORDS,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_CUTOFF)
            .getData();

    assertEqualSpaces(targetSpaces, retrievedSpaces);
  }

  @Test
  void finds_all_spaces_created_after_or_exactly_at_a_date() {
    final Instant cutoff = randomBefore(Instant.now());

    // creates spaces with creation date after or exactly at a certain other one
    Set<Space> targetSpaces = spaceSeeder.createSpacesAfterOrAtCutoff(cutoff);

    // creates spaces with creation date before a certain another one
    spaceSeeder.createSpacesBeforeCutoff(cutoff);

    Query<Space, SpaceCursor> query =
        Query.newBuilder(new SpaceCursor())
            .filter(spaceIsCreatedAfterOrAt(cutoff))
            .limit(targetSpaces.size() * 2)
            .build();
    List<SpaceEntityDto> retrievedSpaces =
        spaceRepository
            .findAll(
                query,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_HEADLINE_MAX_WORDS,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_CUTOFF)
            .getData();

    assertEqualSpaces(targetSpaces, retrievedSpaces);
  }

  @Test
  void finds_all_locked_spaces() {
    // create locked spaces
    final Model<Space> targetSpaceModel =
        Instancio.of(SPACE_MODEL).set(field(Space::isLocked), true).toModel();
    Set<Space> targetSpaces = spaceSeeder.createSpaces(targetSpaceModel);

    // create unlocked spaces
    final Model<Space> nonTargetSpaceModel =
        Instancio.of(SPACE_MODEL).set(field(Space::isLocked), false).toModel();
    spaceSeeder.createSpaces(nonTargetSpaceModel);

    Query<Space, SpaceCursor> query =
        Query.newBuilder(new SpaceCursor())
            .filter(spaceIsLocked())
            .limit(targetSpaces.size() * 2)
            .build();
    List<SpaceEntityDto> retrievedSpaces =
        spaceRepository
            .findAll(
                query,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_HEADLINE_MAX_WORDS,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_CUTOFF)
            .getData();

    assertEqualSpaces(targetSpaces, retrievedSpaces);
  }

  @Test
  void finds_all_hidden_spaces() {
    // create hidden spaces
    Set<Space> targetSpaces = spaceSeeder.createSpaces(HIDDEN_SPACE_MODEL);

    // create discoverable spaces
    spaceSeeder.createSpaces(DISCOVERABLE_SPACE_MODEL);

    Query<Space, SpaceCursor> query =
        Query.newBuilder(new SpaceCursor())
            .filter(spaceIsNotDiscoverable())
            .limit(targetSpaces.size() * 2)
            .build();
    List<SpaceEntityDto> retrievedSpaces =
        spaceRepository
            .findAll(
                query,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_HEADLINE_MAX_WORDS,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_CUTOFF)
            .getData();

    assertEqualSpaces(targetSpaces, retrievedSpaces);
  }

  @Test
  void finds_all_spaces_where_a_student_is_a_member() {
    final User student = userSeeder.createStudent();

    // create spaces where the student is a member
    final Set<Space> targetSpaces = spaceSeeder.createPopulatedSpacesAndAdd(student);

    // create spaces where the student is not a member
    spaceSeeder.createPopulatedSpaces();

    final Query<Space, SpaceCursor> query =
        Query.newBuilder(new SpaceCursor())
            .filter(userIsMemberOfTheSpace(student.getUserId()))
            .limit(targetSpaces.size() * 2)
            .build();
    final List<SpaceEntityDto> retrievedSpaces =
        spaceRepository
            .findAll(
                query,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_HEADLINE_MAX_WORDS,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_CUTOFF)
            .getData();

    assertEqualSpaces(targetSpaces, retrievedSpaces);
  }

  @Test
  void finds_all_discoverable_spaces_or_those_where_a_student_is_a_member() {
    final User student = userSeeder.createStudent();

    // create joined and discoverable spaces
    Set<Space> joinedSpaces = spaceSeeder.createPopulatedSpacesAndAdd(student);
    Set<Space> discoverableSpaces = spaceSeeder.createPopulatedSpaces(DISCOVERABLE_SPACE_MODEL);
    Set<Space> targetSpaces =
        Stream.concat(joinedSpaces.stream(), discoverableSpaces.stream())
            .collect(Collectors.toSet());

    // create discoverable spaces
    spaceSeeder.createPopulatedSpaces(HIDDEN_SPACE_MODEL);

    final Specification<Space> filters =
        SpecificationBuilder.<Space>newBuilder()
            .and(spaceIsDiscoverable())
            .or(spaceIsNotDiscoverable().and(userIsMemberOfTheSpace(student.getUserId())))
            .build();
    final Query<Space, SpaceCursor> query =
        Query.newBuilder(new SpaceCursor()).filter(filters).limit(targetSpaces.size() * 2).build();
    List<SpaceEntityDto> retrievedSpaces =
        spaceRepository
            .findAll(
                query,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_HEADLINE_MAX_WORDS,
                SpaceSummaryDto.DESCRIPTION_SUMMARY_CUTOFF)
            .getData();

    assertEqualSpaces(targetSpaces, retrievedSpaces);
  }
}
