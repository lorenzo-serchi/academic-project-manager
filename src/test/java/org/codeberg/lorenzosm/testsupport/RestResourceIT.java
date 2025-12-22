/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport;

import static io.restassured.config.ObjectMapperConfig.objectMapperConfig;
import static org.codeberg.lorenzosm.testsupport.testdata.models.UserModels.PROFESSOR_MODEL;
import static org.instancio.Select.field;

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
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.testsupport.persistence.PostgresUtils;
import org.instancio.Instancio;
import org.instancio.Model;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

public abstract class RestResourceIT {

  // FIXME: don't hardcode
  private static final String BASE_URI = "http://localhost";
  private static final int PORT = 8081;
  private static final String BASE_PATH = "/api/v1";
  private static final String PROFESSOR_USERNAME = "alice";
  private static final String STUDENT_USERNAME = "bob";
  private static final ObjectMapper OBJECT_MAPPER;
  protected static final String DATA_FIELD_NAME = "data";

  static {
    OBJECT_MAPPER = new ObjectMapper();
    OBJECT_MAPPER.registerModule(new JavaTimeModule());
    OBJECT_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
  }

  private final KeycloakTestClient keycloakClient = new KeycloakTestClient();
  @Inject protected PostgresUtils postgresUtils;
  @Inject UserTransaction transaction;

  @BeforeAll
  static void setupRestAssured() {
    RestAssured.config = RestAssured.config().objectMapperConfig(
        objectMapperConfig().jackson2ObjectMapperFactory((cls, s) -> OBJECT_MAPPER));
    RestAssured.requestSpecification = new RequestSpecBuilder()
        .setBaseUri(BASE_URI)
        .setPort(PORT)
        .setBasePath(BASE_PATH)
        .build();
  }

  @BeforeEach
  void cleanupBefore() throws Exception {
    transaction.begin();
    postgresUtils.cleanupDatabase();
    transaction.commit();
  }

  protected final String getStudentAccessToken() {
    return keycloakClient.getAccessToken(STUDENT_USERNAME);
  }

  protected final String getProfessorAccessToken() {
    return keycloakClient.getAccessToken(PROFESSOR_USERNAME);
  }

  protected @Nonnull Model<User> getProfessorModel() {
    final String payloadEncoded = getProfessorAccessToken().split("\\.")[1];
    final String payload = new String(Base64.getUrlDecoder().decode(payloadEncoded));
    try {
      final JsonNode payloadJson = OBJECT_MAPPER.readTree(payload);
      final String subClaim = payloadJson.required("sub").asText();
      return Instancio.of(PROFESSOR_MODEL)
          .set(field(User::getUserId), UserId.of(subClaim))
          .set(field(User::getUsername), PROFESSOR_USERNAME).toModel();
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    }
  }
}
