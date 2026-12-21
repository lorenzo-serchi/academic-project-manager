/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.validators;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.when;

import jakarta.validation.ConstraintValidatorContext;
import java.util.Locale;
import net.datafaker.Faker;
import io.github.lorenzo_serchi.projectmanager.common.adapters.validation.validators.GooglePhoneNumberConstraintValidator;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.PhoneNumber;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GooglePhoneNumberConstraintValidatorTest {

  @Mock ConstraintValidatorContext contextMock;
  @Mock PhoneNumber phoneNumberMock;

  // SUT
  private GooglePhoneNumberConstraintValidator validator;

  @Test
  void null_value_is_accepted() {
    validator = new GooglePhoneNumberConstraintValidator();
    validator.initialize(phoneNumberMock);
    assertThat(validator.isValid(null, contextMock)).isTrue();
  }

  @Test
  void italian_phone_numbers_are_accepted() {
    final Faker faker = GenerationContext.ofDefault().faker(Locale.ITALY);
    when(phoneNumberMock.regionCode()).thenReturn("IT");
    validator = new GooglePhoneNumberConstraintValidator();
    validator.initialize(phoneNumberMock);

    final String phoneNumber = faker.phoneNumber().phoneNumber();
    assertThat(validator.isValid(phoneNumber, contextMock))
        .withFailMessage(
            "Expected phone number '%s' to be valid italian phone number, but was not.",
            phoneNumber)
        .isTrue();
  }

  @Test
  void italian_cellphone_numbers_are_accepted() {
    final Faker faker = GenerationContext.ofDefault().faker(Locale.ITALY);
    when(phoneNumberMock.regionCode()).thenReturn("IT");
    validator = new GooglePhoneNumberConstraintValidator();
    validator.initialize(phoneNumberMock);

    final String cellphoneNumber = faker.phoneNumber().cellPhone();
    assertThat(validator.isValid(cellphoneNumber, contextMock))
        .withFailMessage(
            "Expected cellphone number '%s' to be valid italian cellphone number, but was not.",
            cellphoneNumber)
        .isTrue();
  }
}
