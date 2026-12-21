/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util;

import static io.restassured.config.ObjectMapperConfig.objectMapperConfig;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.quarkus.test.keycloak.client.KeycloakTestClient;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.transaction.UserTransaction;
import java.util.Base64;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.UserIdExt;
import io.github.lorenzo_serchi.projectmanager.util.persistence.PostgresUtils;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.UserModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.UserSeeder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

public abstract class RestResourceIT extends SeededTest {

  // FIXME [maintainability] [dry] derive these values from configuration
  private static final String BASE_URI = "http://localhost";
  private static final int PORT = 8082;
  private static final String BASE_PATH = "/api/v1";
  private static final String PROFESSOR_USERNAME = "alice";
  private static final String STUDENT_USERNAME = "bob";
  private static final ObjectMapper OBJECT_MAPPER;

  static {
    OBJECT_MAPPER = new ObjectMapper();
    OBJECT_MAPPER.registerModule(new JavaTimeModule());
    OBJECT_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
  }

  private final KeycloakTestClient keycloakClient = new KeycloakTestClient();

  @Inject PostgresUtils postgresUtils;
  @Inject UserTransaction transaction;
  @Inject UserSeeder userSeeder;

  @BeforeAll
  static void setupRestAssured() {
    RestAssured.config =
        RestAssured.config()
            .objectMapperConfig(
                objectMapperConfig().jackson2ObjectMapperFactory((cls, s) -> OBJECT_MAPPER));
    RestAssured.requestSpecification =
        new RequestSpecBuilder().setBaseUri(BASE_URI).setPort(PORT).setBasePath(BASE_PATH).build();
  }

  @BeforeEach
  void cleanup() throws Exception {
    transaction.begin();
    postgresUtils.cleanupDatabase();
    transaction.commit();
  }

  protected final @Nonnull String getStudentAccessToken() {
    return keycloakClient.getAccessToken(STUDENT_USERNAME);
  }

  /**
   * Creates a student with the student access token.
   *
   * <p>This method requires a transaction to be active.
   *
   * @see #getStudentAccessToken()
   */
  protected final @Nonnull User createStudent() {
    final String studentToken = getStudentAccessToken();
    return userSeeder.createUser(getUserModel(studentToken, UserModel.newStudentBuilder()));
  }

  protected final @Nonnull String getProfessorAccessToken() {
    return keycloakClient.getAccessToken(PROFESSOR_USERNAME);
  }

  /**
   * Creates a professor with the professor access token.
   *
   * <p>This method requires a transaction to be active.
   *
   * @see #getProfessorAccessToken()
   */
  protected final @Nonnull User createProfessor() {
    final String professorToken = keycloakClient.getAccessToken(PROFESSOR_USERNAME);
    return userSeeder.createUser(getUserModel(professorToken, UserModel.newProfessorBuilder()));
  }

  private @Nonnull UserModel getUserModel(
      @Nonnull String token, @Nonnull UserModel.Builder userModelBuilder) {
    final String payloadEncoded = token.split("\\.")[1];
    final String payload = new String(Base64.getUrlDecoder().decode(payloadEncoded));
    try {
      final JsonNode payloadJson = OBJECT_MAPPER.readTree(payload);
      final String subClaim = payloadJson.required("sub").asText();
      final String upnClaim = payloadJson.required("upn").asText();
      return userModelBuilder
          .userId(ctx -> UserIdExt.of(subClaim))
          .username(ctx -> upnClaim)
          .build();
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    }
  }
}
