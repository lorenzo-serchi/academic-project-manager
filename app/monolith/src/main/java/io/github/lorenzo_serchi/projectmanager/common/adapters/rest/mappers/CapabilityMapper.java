/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers;

import io.quarkiverse.httpproblem.HttpProblem;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.AuthzCapability;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.CapabilityDto;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.mappers.errormappers.HttpProblemMapper;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

@ApplicationScoped
public class CapabilityMapper {
  private final HttpProblemMapper httpProblemMapper;

  @Inject
  public CapabilityMapper(@Nonnull HttpProblemMapper httpProblemMapper) {
    this.httpProblemMapper = httpProblemMapper;
  }

  public @Nonnull CapabilityDto toDto(@Nonnull DomainCapability capability) {
    final Set<DomainException> domainExceptions = capability.getDenialReasons();
    return new CapabilityDto(
        capability.isGranted(),
        domainExceptions == null
            ? null
            : domainExceptions.stream()
                .map(httpProblemMapper::toProblem)
                .collect(Collectors.toSet()));
  }

  public @Nonnull CapabilityDto toDto(@Nonnull AuthzCapability capability) {
    final Set<WebApplicationException> authzExceptions = capability.getDenialReasons();
    return new CapabilityDto(
        capability.isGranted(),
        authzExceptions == null
            ? null
            : authzExceptions.stream()
                .map(httpProblemMapper::toProblem)
                .collect(Collectors.toSet()));
  }

  /**
   * Creates a {@link CapabilityDto} by combining the {@code authzCapability} with the {@code
   * domainCapability} by prioritizing the former's reason(s).
   *
   * @see AuthzCapability
   * @see DomainCapability
   */
  public @Nonnull CapabilityDto toDto(
      @Nonnull AuthzCapability authzCapability, @Nonnull DomainCapability domainCapability) {
    return doToDto(authzCapability, domainCapability, true);
  }

  /**
   * Creates a {@link CapabilityDto} by combining the {@code authzCapability} with the {@code
   * domainCapability} by prioritizing the former's reason(s).
   *
   * @param includeReasons whether to include the denial reason(s) (if any) in the resulting DTO
   * @see AuthzCapability
   * @see DomainCapability
   */
  public @Nonnull CapabilityDto toDto(
      @Nonnull AuthzCapability authzCapability,
      @Nonnull DomainCapability domainCapability,
      boolean includeReasons) {
    return doToDto(authzCapability, domainCapability, includeReasons);
  }

  private @Nonnull CapabilityDto doToDto(
      @Nonnull AuthzCapability authzCapability,
      @Nonnull DomainCapability domainCapability,
      boolean includeReasons) {
    final Set<HttpProblem> reasons;
    if (includeReasons) {
      if (authzCapability.getDenialReasons() != null) {
        reasons =
            authzCapability.getDenialReasons().stream()
                .map(httpProblemMapper::toProblem)
                .collect(Collectors.toSet());
      } else if (domainCapability.getDenialReasons() != null) {
        reasons =
            domainCapability.getDenialReasons().stream()
                .map(httpProblemMapper::toProblem)
                .collect(Collectors.toSet());
      } else {
        reasons = null;
      }
    } else {
      reasons = null;
    }
    return new CapabilityDto(authzCapability.isGranted() && domainCapability.isGranted(), reasons);
  }
}
