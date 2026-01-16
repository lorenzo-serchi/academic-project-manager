/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.mappers.exceptionmappers;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.codeberg.lorenzosm.common.adapters.rest.i18n.LocalizationService;
import org.codeberg.lorenzosm.common.adapters.rest.util.Problem;
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityExistsException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.EntityExistsError;

@Provider
public class EntityExistsExceptionMapper implements ExceptionMapper<EntityExistsException> {

  private final LocalizationService localizationService;

  @Inject
  public EntityExistsExceptionMapper(@Nonnull LocalizationService localizationService) {
    this.localizationService = localizationService;
  }

  @Override
  public Response toResponse(EntityExistsException e) {
    final EntityExistsError error = e.error();
    if (error == null) {
      return Problem.ConflictProblem.of().toResponse();
    } else {
      final Object[] args = e.args();
      final String localizedMessage =
          localizationService.getLocalizedMessage(error.errorId(), args);
      return Problem.ConflictProblem.of(localizedMessage).toResponse();
    }
  }
}
