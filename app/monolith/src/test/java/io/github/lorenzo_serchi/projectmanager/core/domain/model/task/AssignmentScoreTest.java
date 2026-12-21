/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.task;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.math.BigDecimal;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.assignment.AssignmentScore;
import org.junit.jupiter.api.Test;

class AssignmentScoreTest {

  @Test
  void two_scores_with_same_value_but_different_honors_are_different() {
    AssignmentScore firstScore = AssignmentScore.of(new BigDecimal("30")).build();
    AssignmentScore secondScore = AssignmentScore.of(new BigDecimal("30")).withHonors(true).build();
    assertThat(firstScore).isNotEqualTo(secondScore);
  }

  @Test
  void creating_a_score_with_a_non_maximum_value_and_with_honors_is_not_possible() {
    final var score1 = AssignmentScore.of(new BigDecimal("28")).withHonors(true);
    assertThatThrownBy(score1::build).isInstanceOf(AssignmentException.class);

    final var score2 = AssignmentScore.of(new BigDecimal("0")).withHonors(true);
    assertThatThrownBy(score2::build).isInstanceOf(AssignmentException.class);
  }

  @Test
  void creating_a_score_with_expected_values_is_successful() {
    final var score1 = AssignmentScore.of(new BigDecimal("28"));
    assertDoesNotThrow(score1::build);
    final var score2 = AssignmentScore.of(new BigDecimal("28")).withHonors(false);
    assertDoesNotThrow(score2::build);
    final var score3 = AssignmentScore.of(new BigDecimal("0"));
    assertDoesNotThrow(score3::build);
    final var score4 = AssignmentScore.of(new BigDecimal("0")).withHonors(false);
    assertDoesNotThrow(score4::build);
    final var score5 = AssignmentScore.of(new BigDecimal("17.5"));
    assertDoesNotThrow(score5::build);
    final var score6 = AssignmentScore.of(new BigDecimal("17.5")).withHonors(false);
    assertDoesNotThrow(score6::build);
    final var score7 = AssignmentScore.of(new BigDecimal("30"));
    assertDoesNotThrow(score7::build);
    final var score8 = AssignmentScore.of(new BigDecimal("30")).withHonors(false);
    assertDoesNotThrow(score8::build);
    final var score9 = AssignmentScore.of(new BigDecimal("30")).withHonors(true);
    assertDoesNotThrow(score9::build);
  }

  @Test
  void creating_a_score_with_unexpected_but_valid_values_is_successful() {
    final var score1 = AssignmentScore.of(new BigDecimal("00000022.5000000"));
    assertDoesNotThrow(score1::build);
    final var score2 = AssignmentScore.of(new BigDecimal("290000000e-7")).withHonors(false);
    assertDoesNotThrow(score2::build);
    final var score3 = AssignmentScore.of(new BigDecimal("225000000e-7"));
    assertDoesNotThrow(score3::build);
  }

  @Test
  void two_scores_with_same_value_but_different_scale_are_equal() {
    final AssignmentScore score1 = AssignmentScore.of(new BigDecimal("0.5")).build();
    final AssignmentScore score2 = AssignmentScore.of(new BigDecimal("0.50")).build();
    assertThat(score1).isEqualTo(score2);
  }
}
