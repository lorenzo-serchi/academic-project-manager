/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.mappers.exceptionmappers;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.codeberg.lorenzosm.common.adapters.rest.i18n.LocalizationService;
import org.codeberg.lorenzosm.common.adapters.rest.util.Problem;
import org.codeberg.lorenzosm.common.adapters.rest.util.Problem.BadRequestProblem;

@Provider
public class BadRequestExceptionMapper implements ExceptionMapper<BadRequestException> {

  private final LocalizationService localizationService;

  @Inject
  public BadRequestExceptionMapper(@Nonnull LocalizationService localizationService) {
    this.localizationService = localizationService;
  }

  @Override
  public Response toResponse(BadRequestException exception) {
    final String localizedMessage =
        localizationService.getLocalizedMessage(BadRequestProblem.MESSAGE_ID);
    return Problem.BadRequestProblem.of(localizedMessage).toResponse();
  }
}
