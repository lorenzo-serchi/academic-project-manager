/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.validation.validators;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;
import jakarta.enterprise.context.Dependent;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.PhoneNumber;

// FIXME [portability] this uses a Quarkus specific feature
//  (see: https://quarkus.io/guides/validation#constraint-validators-as-beans)
@Dependent
public class GooglePhoneNumberConstraintValidator
    implements ConstraintValidator<PhoneNumber, String> {

  private String regionCode;

  @Override
  public void initialize(PhoneNumber constraintAnnotation) {
    ConstraintValidator.super.initialize(constraintAnnotation);
    regionCode = constraintAnnotation.regionCode();
  }

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (value == null) {
      return true;
    }
    PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();
    Phonenumber.PhoneNumber phoneNumber;
    try {
      phoneNumber = phoneUtil.parse(value, regionCode);
    } catch (NumberParseException e) {
      return false;
    }
    return phoneUtil.isValidNumber(phoneNumber);
  }
}
