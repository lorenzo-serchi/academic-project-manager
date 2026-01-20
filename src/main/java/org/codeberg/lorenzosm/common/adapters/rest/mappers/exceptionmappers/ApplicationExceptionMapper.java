/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.mappers.exceptionmappers;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.transaction.RollbackException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.codeberg.lorenzosm.common.adapters.rest.i18n.LocalizationService;
import org.codeberg.lorenzosm.common.adapters.rest.util.Problem.BadRequestProblem;
import org.codeberg.lorenzosm.common.adapters.rest.util.Problem.ConflictProblem;
import org.codeberg.lorenzosm.common.adapters.rest.util.Problem.InternalProblem;
import org.codeberg.lorenzosm.common.application.exceptions.ApplicationException;
import org.hibernate.exception.ConstraintViolationException;
import org.hibernate.exception.ConstraintViolationException.ConstraintKind;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Provider
public class ApplicationExceptionMapper implements ExceptionMapper<ApplicationException> {

  private static final Logger log = LoggerFactory.getLogger(ApplicationExceptionMapper.class);
  private final LocalizationService localizationService;

  @Inject
  public ApplicationExceptionMapper(@Nonnull LocalizationService localizationService) {
    this.localizationService = localizationService;
  }

  @Override
  public Response toResponse(ApplicationException e) {
    return switch (e.appError()) {
      case MISMATCHED_REQUEST_REVIEW_TYPE -> {
        final String localizedMessage =
            localizationService.getLocalizedMessage(e.appError().errorId());
        yield BadRequestProblem.of(localizedMessage).toResponse();
      }
      case CONCURRENCY -> {
        final String localizedMessage =
            localizationService.getLocalizedMessage(e.appError().errorId());
        yield ConflictProblem.of(localizedMessage).toResponse();
      }
      case PERSISTENCE -> {
        if (e.getCause() instanceof RollbackException rbe
            && rbe.getCause() instanceof ConstraintViolationException cve
            && cve.getKind() == ConstraintKind.UNIQUE) {
          final String localizedMessage =
              localizationService.getLocalizedMessage(ConflictProblem.MESSAGE_ID);
          yield ConflictProblem.of(localizedMessage).toResponse();
        }
        yield logAndReturnError(e);
      }
      case DATA_CORRUPTION, GENERIC -> logAndReturnError(e);
    };
  }

  private Response logAndReturnError(@Nonnull ApplicationException e) {
    log.error("Application error of type '{}' occurred.", e.appError(), e);
    final String localizedMessage =
        localizationService.getLocalizedMessage(InternalProblem.MESSAGE_ID);
    return InternalProblem.of(localizedMessage).toResponse();
  }
}
