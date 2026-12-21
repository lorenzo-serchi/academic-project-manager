/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static io.github.lorenzo_serchi.projectmanager.util.testdata.util.InstantUtils.randomAfter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.TextNode;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import net.datafaker.Faker;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FakeInstant;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@QuarkusTest
class JsonPatchUtilTest {

  @Inject JsonPatchUtil patchUtil;

  @Disabled("Not aligned with code")
  @Test
  void cannot_apply_a_patch_to_a_dto_that_violates_its_constraints() {
    // Given
    final Faker faker = GenerationContext.ofDefault().faker();

    // a dto with Jakarta Bean Validation annotations that is valid
    final TestDto dto =
        new TestDto(
            faker.text().text(0, 50),
            faker.options().option(faker.bool().bool(), null),
            FakeInstant.MIN,
            new TestDto2(faker.text().text(1, 50)));

    // patches that violate the declared constraints
    final JsonNodeFactory nf = JsonNodeFactory.instance;
    final JsonNode nullViolationConstraintPatch = nf.objectNode().putNull("a");
    final JsonNode timeViolationConstraintPatch =
        nf.objectNode().set("c", new TextNode(randomAfter(FakeInstant.FUTURE).toString()));
    final JsonNode nestedViolationPatch =
        nf.objectNode().set("dto", nf.objectNode().set("d", new TextNode("")));

    // Then
    assertThatThrownBy(
            () -> patchUtil.applyMergePatch(TestDto.class, dto, nullViolationConstraintPatch))
        .isInstanceOf(ConstraintViolationException.class);
    assertThatThrownBy(
            () -> patchUtil.applyMergePatch(TestDto.class, dto, timeViolationConstraintPatch))
        .isInstanceOf(ConstraintViolationException.class);
    assertThatThrownBy(() -> patchUtil.applyMergePatch(TestDto.class, dto, nestedViolationPatch))
        .isInstanceOf(ConstraintViolationException.class);
  }

  private record TestDto2(@NotBlank String d) {}

  private record TestDto(
      @Schema(name = "a") @NotNull String a,
      @Schema(name = "b") Boolean b,
      @Schema(name = "c") @PastOrPresent Instant c,
      @Schema(name = "dto") @Valid TestDto2 dto) {}
}
