/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.common.adapters.rest.exceptions.exceptionmappers;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.exceptions.RestException;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.i18n.LocalizationService;
import org.codeberg.lorenzosm.projectmanager.common.adapters.rest.util.Problem;

@Provider
public class RestExceptionMapper implements ExceptionMapper<RestException> {

  private final LocalizationService localizationService;

  @Inject
  public RestExceptionMapper(LocalizationService localizationService) {
    this.localizationService = localizationService;
  }

  @Override
  public Response toResponse(RestException e) {
    final String localizedMessage = localizationService.getLocalizedMessage(e.errorId(), e.args());
    return Problem.BadRequestProblem.of(localizedMessage).toResponse();
  }
}
