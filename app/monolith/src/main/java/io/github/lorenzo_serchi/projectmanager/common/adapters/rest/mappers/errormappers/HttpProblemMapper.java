/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.errormappers;

import io.quarkiverse.httpproblem.HttpProblem;
import jakarta.annotation.Nonnull;
import jakarta.ws.rs.WebApplicationException;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

// FIXME [portability] this uses a Quarkus specific extension.
//  (see: https://quarkus.io/extensions/io.quarkiverse.httpproblem/quarkus-http-problem/)
public interface HttpProblemMapper {

  @Nonnull
  HttpProblem toProblem(@Nonnull DomainException e);

  @Nonnull
  HttpProblem toProblem(@Nonnull WebApplicationException e);
}
