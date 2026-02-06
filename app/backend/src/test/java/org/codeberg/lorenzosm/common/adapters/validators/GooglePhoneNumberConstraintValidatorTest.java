/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.validators;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.when;

import jakarta.validation.ConstraintValidatorContext;
import java.util.Locale;
import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.user.PhoneNumber;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.junit.InstancioExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@ExtendWith(InstancioExtension.class)
class GooglePhoneNumberConstraintValidatorTest {

  @Mock ConstraintValidatorContext contextMock;
  @Mock PhoneNumber phoneNumberMock;
  GooglePhoneNumberConstraintValidator validator;

  @Test
  void null_value_is_accepted() {
    validator = new GooglePhoneNumberConstraintValidator();
    validator.initialize(phoneNumberMock);
    assertThat(validator.isValid(null, contextMock)).isTrue();
  }

  @Test
  void italian_phone_numbers_are_accepted() {
    final Faker faker = FakerFactory.fromInstancio(Locale.ITALY);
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
    final Faker faker = FakerFactory.fromInstancio(Locale.ITALY);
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
