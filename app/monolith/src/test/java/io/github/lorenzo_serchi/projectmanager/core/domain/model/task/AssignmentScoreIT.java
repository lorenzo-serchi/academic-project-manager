/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.task;

import static org.assertj.core.api.Assertions.assertThat;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.math.BigDecimal;
import java.util.Set;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentScore;
import org.junit.jupiter.api.Test;

@QuarkusTest
class AssignmentScoreIT {

  @Inject Validator validator;

  private void isInvalidScore(@Nonnull AssignmentScore score) {
    final Set<ConstraintViolation<AssignmentScore>> violations = validator.validate(score);
    assertThat(violations).isNotEmpty();
  }

  @Test
  void a_score_with_a_negative_value_is_not_valid() {
    final AssignmentScore score1 = AssignmentScore.of(new BigDecimal("-1.0")).build();
    isInvalidScore(score1);

    final AssignmentScore score2 = AssignmentScore.of(new BigDecimal("-1000000000")).build();
    isInvalidScore(score2);
  }

  @Test
  void a_score_with_a_value_greater_than_the_maximum_is_not_valid() {
    final AssignmentScore score1 = AssignmentScore.of(new BigDecimal("30.0000001")).build();
    isInvalidScore(score1);

    final AssignmentScore score2 = AssignmentScore.of(new BigDecimal("5000000000000")).build();
    isInvalidScore(score2);
  }

  @Test
  void a_score_with_non_half_point_increments_is_not_valid() {
    final AssignmentScore score1 = AssignmentScore.of(new BigDecimal("28.000000001")).build();
    isInvalidScore(score1);

    final AssignmentScore score2 = AssignmentScore.of(new BigDecimal("0.4999999999")).build();
    isInvalidScore(score2);

    final AssignmentScore score3 = AssignmentScore.of(new BigDecimal("5.51")).build();
    isInvalidScore(score3);
  }
}
