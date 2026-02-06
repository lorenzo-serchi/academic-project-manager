/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.adapters.rest.space;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.codeberg.lorenzosm.testsupport.testdata.models.SpaceModels.DISCOVERABLE_SPACE_MODEL;
import static org.codeberg.lorenzosm.testsupport.testdata.models.SpaceModels.HIDDEN_SPACE_MODEL;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.transaction.UserTransaction;
import java.util.List;
import java.util.Set;
import org.codeberg.lorenzosm.core.application.dto.space.out.SpaceDto;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.core.domain.model.space.SpaceId;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.testsupport.RestResourceIT;
import org.codeberg.lorenzosm.testsupport.testdata.seeders.SpaceSeeder;
import org.codeberg.lorenzosm.testsupport.testdata.seeders.UserSeeder;
import org.instancio.junit.InstancioExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@QuarkusTest
@ExtendWith(InstancioExtension.class)
class SpaceResourceTest extends RestResourceIT {

  @Inject UserTransaction transaction;
  @Inject SpaceSeeder spaceSeeder;
  @Inject UserSeeder userSeeder;

  @Test
  void anonymous_users_listing_hidden_spaces_get_an_empty_result() throws Exception {
    transaction.begin();
    // create hidden and discoverable spaces
    spaceSeeder.createSpaces(HIDDEN_SPACE_MODEL);
    spaceSeeder.createSpaces(DISCOVERABLE_SPACE_MODEL);
    transaction.commit();

    final List<SpaceDto> retrievedSpaces =
        given()
            .queryParam("discoverable", false)
            .when().get("/spaces")
            .then().statusCode(200)
            .extract().body().jsonPath().getList(DATA_FIELD_NAME, SpaceDto.class);

    assertThat(retrievedSpaces).isEmpty();
  }

  @Test
  void anonymous_users_can_list_discoverable_spaces() {
    given().queryParam("discoverable", true).when().get("/spaces").then().statusCode(200);
  }

  @Test
  void anonymous_users_listing_spaces_where_they_are_a_member_returns_an_empty_result() {
    final List<SpaceDto> retrievedSpaces =
        given()
            .queryParam("member", true)
            .queryParam("limit", spaceSeeder.getSpaceCount() * 2)
            .when().get("/spaces")
            .then().statusCode(200)
            .extract().body().jsonPath().getList(DATA_FIELD_NAME, SpaceDto.class);

    assertThat(retrievedSpaces).isEmpty();
  }

  @Test
  void professors_can_list_hidden_spaces_they_created() throws Exception {
    final String professorToken = getProfessorAccessToken();

    transaction.begin();
    // create hidden spaces with the professor as organizer
    final User professor = userSeeder.createUser(getProfessorModel());
    final Set<Space> targetSpaces =
        spaceSeeder.createSpacesForProfessor(HIDDEN_SPACE_MODEL, professor);

    // create more spaces
    spaceSeeder.createSpaces();
    transaction.commit();

    final List<SpaceDto> retrievedSpaces =
        given()
            .auth().oauth2(professorToken)
            .queryParam("discoverable", false)
            .queryParam("limit", spaceSeeder.getSpaceCount() * 2)
            .when().get("/spaces")
            .then().statusCode(200)
            .extract().body().jsonPath().getList(DATA_FIELD_NAME, SpaceDto.class);

    assertEqualSpaces(targetSpaces, retrievedSpaces);
  }

  @Test
  void students_not_members_of_a_hidden_space_cannot_view_it() throws Exception {
    final String studentToken = getProfessorAccessToken();

    transaction.begin();
    spaceSeeder.createSpaces(HIDDEN_SPACE_MODEL);
    transaction.commit();

    final List<SpaceDto> retrievedSpaces =
        given()
            .auth().oauth2(studentToken)
            .queryParam("discoverable", false)
            .queryParam("limit", spaceSeeder.getSpaceCount() * 2)
            .when().get("/spaces")
            .then().statusCode(200)
            .extract().body().jsonPath().getList(DATA_FIELD_NAME, SpaceDto.class);

    assertThat(retrievedSpaces).isEmpty();
  }

  @Test
  void students_not_members_of_a_discoverable_space_can_list_them_with_not_member_filter()
      throws Exception {
    final String studentToken = getProfessorAccessToken();

    transaction.begin();
    final Set<Space> targetSpaces = spaceSeeder.createSpaces(DISCOVERABLE_SPACE_MODEL);
    transaction.commit();

    final List<SpaceDto> retrievedSpaces =
        given()
            .auth().oauth2(studentToken)
            .queryParam("member", false)
            .queryParam("limit", spaceSeeder.getSpaceCount() * 2)
            .when().get("/spaces")
            .then().statusCode(200)
            .extract().body().jsonPath().getList(DATA_FIELD_NAME, SpaceDto.class);

    assertEqualSpaces(targetSpaces, retrievedSpaces);
  }

  private void assertEqualSpaces(
      @Nonnull Set<Space> targetSpaces, @Nonnull List<SpaceDto> retrievedSpaces) {
    final List<String> targetIds =
        targetSpaces.stream().map(Space::getSpaceId).map(SpaceId::asString).toList();

    final List<String> retrievedIds = retrievedSpaces.stream().map(SpaceDto::getId).toList();

    assertThat(retrievedIds)
        .hasSize(targetIds.size())
        .containsExactlyInAnyOrderElementsOf(targetIds);
  }
}
