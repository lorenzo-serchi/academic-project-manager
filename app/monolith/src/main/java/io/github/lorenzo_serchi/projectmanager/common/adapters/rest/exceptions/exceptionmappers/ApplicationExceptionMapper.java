/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.exceptions.exceptionmappers;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.i18n.LocalizationService;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.Problem.BadRequestProblem;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.Problem.ConflictProblem;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util.Problem.InternalProblem;
import io.github.lorenzo_serchi.projectmanager.common.application.ApplicationException;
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
      case CONCURRENCY, CONFLICT -> {
        final String localizedMessage =
            localizationService.getLocalizedMessage(e.appError().errorId());
        yield ConflictProblem.of(localizedMessage).toResponse();
      }
      case PERSISTENCE, DATA_CORRUPTION, GENERIC -> logAndReturnError(e);
    };
  }

  private Response logAndReturnError(@Nonnull ApplicationException e) {
    log.error("Application error of type '{}' occurred.", e.appError(), e);
    final String localizedMessage =
        localizationService.getLocalizedMessage(InternalProblem.MESSAGE_ID);
    return InternalProblem.of(localizedMessage).toResponse();
  }
}
