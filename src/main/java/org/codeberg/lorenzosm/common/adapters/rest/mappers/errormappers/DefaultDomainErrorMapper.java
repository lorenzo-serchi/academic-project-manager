/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.mappers.errormappers;

import io.quarkiverse.resteasy.problem.HttpProblem;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.UriBuilder;
import java.net.URI;
import java.util.Map;
import org.codeberg.lorenzosm.common.adapters.rest.i18n.LocalizationService;
import org.codeberg.lorenzosm.common.adapters.rest.util.Problem;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;
import org.codeberg.lorenzosm.core.domain.model.space.exceptions.SpaceException.SpaceError;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/*
 * FIXME: [portability] this uses a Quarkus specific extension.
 * see: https://quarkus.io/extensions/io.quarkiverse.resteasy-problem/quarkus-resteasy-problem/
 */

/**
 * Mapper for converting domain errors to RFC 9457 compatible {@code problem details}.
 */
@RequestScoped
public class DefaultDomainErrorMapper implements DomainErrorMapper {

  private static final Logger log = LoggerFactory.getLogger(DefaultDomainErrorMapper.class);
  private static final URI BASE_URL = URI.create("https://example.org/errors");

  // TODO: add all error mappings
  /**
   * Map that associates domain errors to URL paths used to construct the problem {@code type}
   * member.
   *
   * <p>Not including a domain error here will hide it behind the {@code BASE_URL}.
   */
  private static final Map<DomainError, String> ERROR_PATH_MAP =
      Map.ofEntries(
          Map.entry(SpaceError.PASSWORDS_MATCH, "space-passwords-match"),
          Map.entry(SpaceError.ADVISOR_PASSWORD_TOO_WEAK, "advisor-password-too-weak"),
          Map.entry(SpaceError.CANDIDATE_PASSWORD_TOO_WEAK, "candidate-password-too-weak")
      );

  private final LocalizationService localizationService;

  @Inject
  public DefaultDomainErrorMapper(LocalizationService localizationService) {
    this.localizationService = localizationService;
  }

  public @Nonnull HttpProblem toProblem(@Nonnull DomainError domainError, @Nonnull Object... args) {
    final URI problemType = toProblemType(domainError);

    // hides problem detail if problem type equals base url
    final String problemDetail;
    if (!problemType.equals(BASE_URL)) {
      problemDetail = localizationService.getLocalizedMessage(domainError.errorId(), args);
    } else {
      problemDetail = null;
    }

    return new Problem.ForbiddenProblem(problemDetail, problemType);
  }

  private URI toProblemType(@Nonnull DomainError error) {
    final UriBuilder uriBuilder = UriBuilder.fromUri(BASE_URL);

    final String errorPath = ERROR_PATH_MAP.get(error);
    if (errorPath != null) {
      return uriBuilder.path(errorPath).build();
    } else {
      final String errorId = error.errorId();
      log.warn("No problem type defined for domain error with id '{}'.", errorId);
      return uriBuilder.build();
    }
  }
}
