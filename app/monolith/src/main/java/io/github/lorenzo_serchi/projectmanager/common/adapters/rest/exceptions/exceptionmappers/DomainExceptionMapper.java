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
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.errormappers.HttpProblemMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

@Provider
public class DomainExceptionMapper implements ExceptionMapper<DomainException> {

  private final HttpProblemMapper httpProblemMapper;

  @Inject
  public DomainExceptionMapper(@Nonnull HttpProblemMapper httpProblemMapper) {
    this.httpProblemMapper = httpProblemMapper;
  }

  @Override
  public Response toResponse(@Nonnull DomainException e) {
    return httpProblemMapper.toProblem(e).toResponse();
  }
}
