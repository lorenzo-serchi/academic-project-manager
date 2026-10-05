/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.adapters.validation.valueextractors;

import jakarta.validation.valueextraction.ExtractedValue;
import jakarta.validation.valueextraction.ValueExtractor;
import java.util.List;
import org.codeberg.lorenzosm.projectmanager.common.application.dto.out.CursoredPageDto;

public class CursoredPageDtoHibernateValueExtractor
    implements ValueExtractor<CursoredPageDto<@ExtractedValue ?>> {

  @Override
  public void extractValues(CursoredPageDto<?> originalValue, ValueReceiver receiver) {
    final List<?> items = originalValue.items();
    for (int i = 0; i < items.size(); i++) {
      receiver.indexedValue(null, i, items.get(i));
    }
  }
}
