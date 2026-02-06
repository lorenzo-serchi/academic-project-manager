/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.mappers.exceptionmappers;

import jakarta.annotation.Nonnull;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.codeberg.lorenzosm.common.adapters.rest.mappers.errormappers.DomainErrorMapper;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;

@Provider
public class DomainExceptionMapper implements ExceptionMapper<DomainException> {

  private final DomainErrorMapper domainErrorMapper;

  @Inject
  public DomainExceptionMapper(@Nonnull DomainErrorMapper domainErrorMapper) {
    this.domainErrorMapper = domainErrorMapper;
  }

  @Override
  public Response toResponse(@Nonnull DomainException e) {
    final DomainError domainError = e.domainError();
    final Object[] args = e.args();
    return domainErrorMapper.toProblem(domainError, args).toResponse();
  }
}
