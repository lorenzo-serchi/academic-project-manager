/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.validation.validators;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.math.BigDecimal;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.HalfStep;

// FIXME [portability] this uses a Quarkus specific feature
//  (see: https://quarkus.io/guides/validation#constraint-validators-as-beans)
@ApplicationScoped
public class DefaultHalfStepConstraintValidator
    implements ConstraintValidator<HalfStep, BigDecimal> {

  private static final BigDecimal STEP = new BigDecimal("0.5");

  @Override
  public boolean isValid(BigDecimal value, ConstraintValidatorContext context) {
    if (value == null) {
      return true;
    }
    return value.remainder(STEP).compareTo(BigDecimal.ZERO) == 0;
  }
}
