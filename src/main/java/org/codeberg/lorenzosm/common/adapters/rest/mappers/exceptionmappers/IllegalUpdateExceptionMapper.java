/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.mappers.exceptionmappers;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.codeberg.lorenzosm.common.adapters.rest.exceptions.IllegalUpdateException;
import org.codeberg.lorenzosm.common.adapters.rest.i18n.LocalizationService;
import org.codeberg.lorenzosm.common.adapters.rest.util.Problem;

@Provider
public class IllegalUpdateExceptionMapper implements ExceptionMapper<IllegalUpdateException> {

  private final LocalizationService localizationService;

  @Inject
  public IllegalUpdateExceptionMapper(LocalizationService localizationService) {
    this.localizationService = localizationService;
  }

  @Override
  public Response toResponse(IllegalUpdateException exception) {
    final String localizedMessage =
        localizationService.getLocalizedMessage(exception.messageKey(), exception.fieldName(), exception.fieldValue());
    return new Problem.ForbiddenProblem(localizedMessage).toResponse();
  }
}
