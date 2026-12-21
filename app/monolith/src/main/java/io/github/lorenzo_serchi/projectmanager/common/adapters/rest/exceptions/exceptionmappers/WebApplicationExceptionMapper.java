/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.exceptions.exceptionmappers;

import jakarta.annotation.Nonnull;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.errormappers.HttpProblemMapper;

@Provider
public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {

  private final HttpProblemMapper httpProblemMapper;

  public WebApplicationExceptionMapper(@Nonnull HttpProblemMapper httpProblemMapper) {
    this.httpProblemMapper = httpProblemMapper;
  }

  @Override
  public Response toResponse(WebApplicationException exception) {
    return httpProblemMapper.toProblem(exception).toResponse();
  }
}
