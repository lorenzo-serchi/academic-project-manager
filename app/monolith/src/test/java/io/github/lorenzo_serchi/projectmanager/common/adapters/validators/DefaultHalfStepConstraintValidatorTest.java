/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.validators;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import jakarta.validation.ConstraintValidatorContext;
import java.math.BigDecimal;
import io.github.lorenzo_serchi.projectmanager.common.adapters.validation.validators.DefaultHalfStepConstraintValidator;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.HalfStep;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultHalfStepConstraintValidatorTest {

  @Mock ConstraintValidatorContext contextMock;
  @Mock HalfStep halfStepMock;

  // SUT
  private DefaultHalfStepConstraintValidator validator;

  @Test
  void null_value_is_accepted() {
    validator = new DefaultHalfStepConstraintValidator();
    validator.initialize(halfStepMock);
    assertThat(validator.isValid(null, contextMock)).isTrue();
  }

  @Test
  void non_half_point_increments_are_invalid() {
    validator = new DefaultHalfStepConstraintValidator();
    validator.initialize(halfStepMock);
    assertThat(validator.isValid(new BigDecimal("28.000000001"), contextMock)).isFalse();
    assertThat(validator.isValid(new BigDecimal("0.4999999999"), contextMock)).isFalse();
    assertThat(validator.isValid(new BigDecimal("5.51"), contextMock)).isFalse();
  }
}
