/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.util;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.fge.jsonpatch.JsonPatchException;
import com.github.fge.jsonpatch.mergepatch.JsonMergePatch;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import net.datafaker.Faker;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.junit.InstancioExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@QuarkusTest
@ExtendWith(InstancioExtension.class)
class JsonPatchUtilTest {

  @Inject JsonPatchUtil jsonPatchUtil;

  @Test
  void cannot_apply_a_patch_to_a_dto_that_violates_its_constraints() {
    final Faker faker = FakerFactory.fromInstancio();

    final TestDto dto =
        new TestDto(
            faker.text().text(0, 50),
            faker.options().option(faker.bool().bool(), null),
            faker.timeAndDate().past(),
            new TestDto2(faker.text().text(1, 50)));

    final JsonNodeFactory nf = JsonNodeFactory.instance;
    final ObjectNode invalidPatchNode1 = nf.objectNode().putNull("a");
    final ObjectNode invalidPatchNode2 =
        nf.objectNode().put("c", faker.timeAndDate().future().toString());
    final ObjectNode invalidPatchNode3 = nf.objectNode();
    invalidPatchNode3.putObject("dto").put("d", "");

    final JsonMergePatch invalidPatch1;
    final JsonMergePatch invalidPatch2;
    final JsonMergePatch invalidPatch3;
    try {
      invalidPatch1 = JsonMergePatch.fromJson(invalidPatchNode1);
      invalidPatch2 = JsonMergePatch.fromJson(invalidPatchNode2);
      invalidPatch3 = JsonMergePatch.fromJson(invalidPatchNode3);
    } catch (JsonPatchException e) {
      throw new RuntimeException(e);
    }

    assertThatThrownBy(() -> jsonPatchUtil.mergePatchDto(dto, invalidPatch1, TestDto.class))
        .isInstanceOf(ConstraintViolationException.class);
    assertThatThrownBy(() -> jsonPatchUtil.mergePatchDto(dto, invalidPatch2, TestDto.class))
        .isInstanceOf(ConstraintViolationException.class);
    assertThatThrownBy(() -> jsonPatchUtil.mergePatchDto(dto, invalidPatch3, TestDto.class))
        .isInstanceOf(ConstraintViolationException.class);
  }

  private record TestDto2(@NotBlank String d) {}

  private record TestDto(
      @NotNull String a, Boolean b, @PastOrPresent Instant c, @Valid TestDto2 dto) {}
}
