/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.UserTransaction;
import java.util.List;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.PaginationOptionsDto;
import io.github.lorenzo_serchi.projectmanager.common.application.dto.out.CursoredPageDto;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.in.query.SpaceListRequest;
import io.github.lorenzo_serchi.projectmanager.core.adapters.rest.space.dto.out.SpacesResponse;
import io.github.lorenzo_serchi.projectmanager.core.application.dto.space.out.SpaceDto;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.SpaceIdExt;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.util.RestResourceIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import org.junit.jupiter.api.Test;

@QuarkusTest
class SpaceResourceIT extends RestResourceIT {

  // API URIs & JSON keys/paths
  private static final String LIST_ENDPOINT_PATH = SpaceResource.SPACES_PATH;
  private static final String LIMIT_KEY = PaginationOptionsDto.LIMIT_KEY;
  private static final String DISCOVERABLE_KEY = SpaceListRequest.DISCOVERABLE_KEY;
  private static final String MEMBER_KEY = SpaceListRequest.MEMBER_KEY;
  private static final String RESPONSE_ITEMS_JSON_PATH =
      SpacesResponse.SPACES_PAGE_KEY + "." + CursoredPageDto.ITEMS_KEY;

  @Inject UserTransaction transaction;

  // SUT
  @Inject SpaceSeeder spaceSeeder;

  @Test
  void anonymous_users_listing_hidden_spaces_receive_an_empty_result() throws Exception {
    // Given
    transaction.begin();
    // hidden and discoverable spaces
    final Set<Space> hiddenSpaces = spaceSeeder.createSpaces(SpaceModel.ofHidden());
    spaceSeeder.createSpaces(SpaceModel.ofDiscoverable());
    transaction.commit();

    // When
    final List<SpaceDto> retrievedSpaces =
        given()
            .queryParam(DISCOVERABLE_KEY, false)
            .queryParam(LIMIT_KEY, hiddenSpaces.size() * 2)
            .when()
            .get(LIST_ENDPOINT_PATH)
            .then()
            .statusCode(200)
            .extract()
            .body()
            .jsonPath()
            .getList(RESPONSE_ITEMS_JSON_PATH, SpaceDto.class);

    // Then
    assertThat(retrievedSpaces).isEmpty();
  }

  @Test
  void anonymous_users_are_authorized_to_list_discoverable_spaces() {
    given()
        .queryParam(DISCOVERABLE_KEY, true)
        .when()
        .get(LIST_ENDPOINT_PATH)
        .then()
        .statusCode(200);
  }

  @Test
  void anonymous_users_listing_spaces_where_they_are_a_member_receive_an_empty_result()
      throws Exception {
    // Given
    transaction.begin();
    final Set<Space> spaces = spaceSeeder.createSpaces();
    transaction.commit();

    // When
    final List<SpaceDto> retrievedSpaces =
        given()
            .queryParam(MEMBER_KEY, true)
            .queryParam(LIMIT_KEY, spaces.size() * 2)
            .when()
            .get(LIST_ENDPOINT_PATH)
            .then()
            .statusCode(200)
            .extract()
            .body()
            .jsonPath()
            .getList(RESPONSE_ITEMS_JSON_PATH, SpaceDto.class);

    // Then
    assertThat(retrievedSpaces).isEmpty();
  }

  @Test
  void professors_listing_hidden_spaces_receive_exactly_every_hidden_space_they_created()
      throws Exception {
    // Given
    transaction.begin();

    // a professor
    final User professor = super.createProfessor();

    // hidden spaces where the professor is the organizer
    final List<String> targetIds =
        spaceSeeder.createSpaces(professor, SpaceModel.ofHidden()).stream()
            .map(Space::getSpaceId)
            .map(SpaceIdExt::toString)
            .toList();

    // spaces where the professor is not an organizer
    spaceSeeder.createSpaces();
    transaction.commit();

    // When
    final List<String> retrievedIds =
        given()
            .auth()
            .oauth2(getProfessorAccessToken())
            .queryParam(DISCOVERABLE_KEY, false)
            .queryParam(LIMIT_KEY, targetIds.size() * 2)
            .when()
            .get(LIST_ENDPOINT_PATH)
            .then()
            .statusCode(200)
            .extract()
            .body()
            .jsonPath()
            .getList(RESPONSE_ITEMS_JSON_PATH, SpaceDto.class)
            .stream()
            .map(SpaceDto::id)
            .toList();

    // Then
    assertThat(retrievedIds).containsExactlyInAnyOrderElementsOf(targetIds);
  }

  @Test
  void students_listing_hidden_spaces_do_not_receive_hidden_spaces_they_are_not_a_member_of()
      throws Exception {
    // Given
    transaction.begin();

    // a student
    super.createStudent();

    // hidden spaces where the student is not a member
    final Set<Space> hiddenSpaces = spaceSeeder.createSpaces(SpaceModel.ofHidden());
    transaction.commit();

    // When
    final List<SpaceDto> retrievedSpaces =
        given()
            .auth()
            .oauth2(getStudentAccessToken())
            .queryParam(DISCOVERABLE_KEY, false)
            .queryParam(LIMIT_KEY, hiddenSpaces.size() * 2)
            .when()
            .get(LIST_ENDPOINT_PATH)
            .then()
            .statusCode(200)
            .extract()
            .body()
            .jsonPath()
            .getList(RESPONSE_ITEMS_JSON_PATH, SpaceDto.class);

    // Then
    assertThat(retrievedSpaces).isEmpty();
  }

  @Test
  void students_listing_discoverable_spaces_receive_exactly_every_discoverable_space()
      throws Exception {
    // Given
    transaction.begin();

    // a student
    super.createStudent();

    // discoverable spaces where the student is not a member
    final List<String> targetIds =
        spaceSeeder.createSpaces(SpaceModel.ofDiscoverable()).stream()
            .map(Space::getSpaceId)
            .map(SpaceIdExt::toString)
            .toList();
    transaction.commit();

    // When
    final List<String> retrievedIds =
        given()
            .auth()
            .oauth2(getStudentAccessToken())
            .queryParam(MEMBER_KEY, false)
            .queryParam(LIMIT_KEY, targetIds.size() * 2)
            .when()
            .get(LIST_ENDPOINT_PATH)
            .then()
            .statusCode(200)
            .extract()
            .body()
            .jsonPath()
            .getList(RESPONSE_ITEMS_JSON_PATH, SpaceDto.class)
            .stream()
            .map(SpaceDto::id)
            .toList();

    // Then
    assertThat(retrievedIds).containsExactlyInAnyOrderElementsOf(targetIds);
  }
}
