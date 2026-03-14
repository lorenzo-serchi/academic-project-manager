/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.mappers.exceptionmappers;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.codeberg.lorenzosm.common.adapters.rest.i18n.LocalizationService;
import org.codeberg.lorenzosm.common.adapters.rest.util.Problem;
import org.codeberg.lorenzosm.common.adapters.rest.util.Problem.ForbiddenProblem;

@Provider
public class ForbiddenExceptionMapper implements ExceptionMapper<ForbiddenException> {

  private final LocalizationService localizationService;

  @Inject
  public ForbiddenExceptionMapper(@Nonnull LocalizationService localizationService) {
    this.localizationService = localizationService;
  }

  @Override
  public Response toResponse(ForbiddenException exception) {
    final String localizedMessage =
        localizationService.getLocalizedMessage(ForbiddenProblem.MESSAGE_ID);
    return Problem.ForbiddenProblem.of(localizedMessage, null).toResponse();
  }
}
