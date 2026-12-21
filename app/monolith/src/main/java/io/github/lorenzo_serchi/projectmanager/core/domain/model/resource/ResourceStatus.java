/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resource;

import static io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;

import jakarta.annotation.Nonnull;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.BiDomainAssertion;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions.ResourceException.ResourceError;

public enum ResourceStatus {
  LIVE,
  ARCHIVED,
  DELETED;

  static final BiDomainAssertion<ResourceStatus, ResourceStatus> transitioning =
      (status, target, runner) -> {
        // exhaustive switching
        @SuppressWarnings("unused")
        final var ignored =
            switch (status) {
              case LIVE ->
                  switch (target) {
                    case LIVE -> runner.addException(ResourceException::ofAlreadyLive);
                    case ARCHIVED -> target;
                    case DELETED -> target;
                  };
              case ARCHIVED ->
                  switch (target) {
                    case LIVE -> target;
                    case ARCHIVED -> runner.addException(ResourceException::ofAlreadyArchived);
                    case DELETED -> target;
                  };
              case DELETED ->
                  switch (target) {
                    case LIVE -> target;
                    case ARCHIVED -> target;
                    case DELETED -> runner.addException(ResourceException::ofAlreadyDeleted);
                  };
            };
      };

  private static final Set<ResourceStatus> LIVE_STATES = Set.of(LIVE);
  private static final Set<ResourceStatus> ARCHIVED_STATES = Set.of(ARCHIVED);
  private static final Set<ResourceStatus> DELETED_STATES = Set.of(DELETED);
  private static final Set<ResourceStatus> NOT_LIVE_STATES = negate(LIVE_STATES);
  private static final Set<ResourceStatus> NOT_ARCHIVED_STATES = negate(ARCHIVED_STATES);
  private static final Set<ResourceStatus> NOT_DELETED_STATES = negate(DELETED_STATES);

  private static @Nonnull Set<ResourceStatus> negate(@Nonnull Set<ResourceStatus> states) {
    return Arrays.stream(values()).filter(s -> !states.contains(s)).collect(Collectors.toSet());
  }

  public @Nonnull ResourceStatus transitionTo(@Nonnull ResourceStatus target) {
    transitioning.assertFor(
        this,
        target,
        notThrowingOn(
            ResourceError.ALREADY_LIVE,
            ResourceError.ALREADY_ARCHIVED,
            ResourceError.ALREADY_DELETED));
    return target;
  }

  public boolean isLive() {
    return LIVE_STATES.contains(this);
  }

  public boolean isNotLive() {
    return NOT_LIVE_STATES.contains(this);
  }

  public boolean isArchived() {
    return ARCHIVED_STATES.contains(this);
  }

  public boolean isNotArchived() {
    return NOT_ARCHIVED_STATES.contains(this);
  }

  public boolean isDeleted() {
    return DELETED_STATES.contains(this);
  }

  public boolean isNotDeleted() {
    return NOT_DELETED_STATES.contains(this);
  }
}
