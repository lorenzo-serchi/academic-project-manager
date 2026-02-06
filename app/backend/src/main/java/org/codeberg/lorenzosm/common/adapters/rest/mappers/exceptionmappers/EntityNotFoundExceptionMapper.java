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
import org.codeberg.lorenzosm.common.domain.model.exceptions.EntityNotFoundException;

@Provider
public class EntityNotFoundExceptionMapper implements ExceptionMapper<EntityNotFoundException> {

  private final LocalizationService localizationService;

  @Inject
  public EntityNotFoundExceptionMapper(@Nonnull LocalizationService localizationService) {
    this.localizationService = localizationService;
  }

  @Override
  public Response toResponse(EntityNotFoundException exception) {
    final String entityId = exception.entityId();

    final String localizedMessage;

    if (entityId == null) {
      // FIXME: [maintainability] don't dynamically construct message bundle keys
      final String messageKey = exception.messageKey() + ".no_key";
      localizedMessage = localizationService.getLocalizedMessage(messageKey);
    } else {
      final String messageKey = exception.messageKey();
      localizedMessage = localizationService.getLocalizedMessage(messageKey, entityId);
    }

    return Problem.NotFoundProblem.of(localizedMessage).toResponse();
  }
}
