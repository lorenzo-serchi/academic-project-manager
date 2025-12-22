/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.mappers.errormappers;

import io.quarkiverse.resteasy.problem.HttpProblem;
import jakarta.annotation.Nonnull;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;

/*
 * FIXME: [portability] this uses a Quarkus specific extension.
 * see: https://quarkus.io/extensions/io.quarkiverse.resteasy-problem/quarkus-resteasy-problem/
 */

public interface DomainErrorMapper {

  @Nonnull
  HttpProblem toProblem(@Nonnull DomainError error, @Nonnull Object... args);
}
