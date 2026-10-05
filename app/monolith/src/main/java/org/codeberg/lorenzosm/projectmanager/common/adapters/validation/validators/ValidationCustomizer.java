/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.adapters.validation.validators;

import io.quarkus.hibernate.validator.ValidatorFactoryCustomizer;
import jakarta.enterprise.context.ApplicationScoped;
import org.codeberg.lorenzosm.projectmanager.common.adapters.validation.valueextractors.CursoredPageDtoHibernateValueExtractor;
import org.codeberg.lorenzosm.projectmanager.common.adapters.validation.valueextractors.NonNullableOptionalFieldHibernateValueExtractor;
import org.codeberg.lorenzosm.projectmanager.common.adapters.validation.valueextractors.NullableOptionalFieldHibernateValueExtractor;
import org.hibernate.validator.BaseHibernateValidatorConfiguration;

// FIXME [portability] this is a Quarkus-specific way to register value extractors
//  (see: https://quarkus.io/guides/validation#hibernate-validator-extension-and-cdi)
@ApplicationScoped
public class ValidationCustomizer implements ValidatorFactoryCustomizer {

  @Override
  public void customize(BaseHibernateValidatorConfiguration<?> configuration) {
    configuration.addValueExtractor(new CursoredPageDtoHibernateValueExtractor());
    configuration.addValueExtractor(new NonNullableOptionalFieldHibernateValueExtractor());
    configuration.addValueExtractor(new NullableOptionalFieldHibernateValueExtractor());
  }
}
