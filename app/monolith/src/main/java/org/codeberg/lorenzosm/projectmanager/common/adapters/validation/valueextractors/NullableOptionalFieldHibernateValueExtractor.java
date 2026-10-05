/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.adapters.validation.valueextractors;

import jakarta.validation.valueextraction.ExtractedValue;
import jakarta.validation.valueextraction.UnwrapByDefault;
import jakarta.validation.valueextraction.ValueExtractor;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.dto.field.NullableOptionalField;

@UnwrapByDefault
public class NullableOptionalFieldHibernateValueExtractor
    implements ValueExtractor<NullableOptionalField<@ExtractedValue ?>> {

  @Override
  public void extractValues(NullableOptionalField<?> originalValue, ValueReceiver receiver) {
    receiver.value(null, originalValue.get());
  }
}
