/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.util;

import io.quarkiverse.httpproblem.HttpProblem;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import io.github.lorenzo_serchi.projectmanager.common.adapters.rest.dto.ProblemTypeDto;

// FIXME [portability] this uses a Quarkus specific extension.
//  (see: https://quarkus.io/extensions/io.quarkiverse.resteasy-problem/quarkus-resteasy-problem/)

/* Factory for RFC 9457 problems. */
public final class Problem {

  private Problem() {
    // This utility class should not be instantiated
  }

  public static class ConflictProblem extends HttpProblem {

    public static final String MESSAGE_ID = "rest.conflict.error";

    public ConflictProblem(@Nonnull HttpProblem.Builder httpProblemBuilder) {
      super(httpProblemBuilder);
    }

    private static HttpProblem.Builder conflictProblemBuilder() {
      return builder()
          .withType(ProblemTypeDto.CONFLICT.asUri())
          .withTitle(Response.Status.CONFLICT.getReasonPhrase())
          .withStatus(Response.Status.CONFLICT);
    }

    public static @Nonnull ConflictProblem of() {
      return new ConflictProblem(conflictProblemBuilder());
    }

    public static @Nonnull ConflictProblem of(@Nullable String detail) {
      final var conflictProblem = conflictProblemBuilder();
      if (detail != null) {
        conflictProblem.withDetail(detail);
      }
      return new ConflictProblem(conflictProblem);
    }

    public static @Nonnull ConflictProblem of(
        @Nullable String detail, @Nullable ProblemTypeDto type) {
      final var conflictProblem = conflictProblemBuilder();
      if (detail != null) {
        conflictProblem.withDetail(detail);
      }
      if (type != null) {
        conflictProblem.withType(type.asUri());
      }
      return new ConflictProblem(conflictProblem);
    }
  }

  public static class UnauthorizedProblem extends HttpProblem {

    public static final String MESSAGE_ID = "rest.unauthorized.error";

    public UnauthorizedProblem(@Nonnull HttpProblem.Builder httpProblemBuilder) {
      super(httpProblemBuilder);
    }

    private static HttpProblem.Builder unauthorizedProblemBuilder() {
      return builder()
          .withType(ProblemTypeDto.UNAUTHORIZED.asUri())
          .withTitle(Status.UNAUTHORIZED.getReasonPhrase())
          .withStatus(Status.UNAUTHORIZED);
    }

    public static @Nonnull UnauthorizedProblem of() {
      return new UnauthorizedProblem(unauthorizedProblemBuilder());
    }

    public static @Nonnull UnauthorizedProblem of(@Nullable String detail) {
      final var unauthorizedProblem = unauthorizedProblemBuilder();
      if (detail != null) {
        unauthorizedProblem.withDetail(detail);
      }
      return new UnauthorizedProblem(unauthorizedProblem);
    }
  }

  public static class NotFoundProblem extends HttpProblem {

    public static final String MESSAGE_ID = "rest.not_found.error";

    private NotFoundProblem(@Nonnull HttpProblem.Builder httpProblemBuilder) {
      super(httpProblemBuilder);
    }

    private static HttpProblem.Builder notFoundProblemBuilder() {
      return builder()
          .withType(ProblemTypeDto.NOT_FOUND.asUri())
          .withTitle(Status.NOT_FOUND.getReasonPhrase())
          .withStatus(Response.Status.NOT_FOUND);
    }

    public static @Nonnull NotFoundProblem of(@Nullable String detail) {
      final var notFoundProblem = notFoundProblemBuilder();
      if (detail != null) {
        notFoundProblem.withDetail(detail);
      }
      return new NotFoundProblem(notFoundProblem);
    }

    public static @Nonnull ConflictProblem of(
        @Nullable String detail, @Nullable ProblemTypeDto type) {
      final var conflictProblem = notFoundProblemBuilder();
      if (detail != null) {
        conflictProblem.withDetail(detail);
      }
      if (type != null) {
        conflictProblem.withType(type.asUri());
      }
      return new ConflictProblem(conflictProblem);
    }
  }

  public static class BadRequestProblem extends HttpProblem {

    public static final String MESSAGE_ID = "rest.bad_request.error";

    private BadRequestProblem(@Nonnull HttpProblem.Builder httpProblemBuilder) {
      super(httpProblemBuilder);
    }

    private static @Nonnull HttpProblem.Builder badRequestProblemBuilder() {
      return builder()
          .withType(ProblemTypeDto.BAD_REQUEST.asUri())
          .withTitle(Status.BAD_REQUEST.getReasonPhrase())
          .withStatus(Response.Status.BAD_REQUEST);
    }

    public static @Nonnull BadRequestProblem of(@Nullable String detail) {
      final var badRequestProblem = badRequestProblemBuilder();
      if (detail != null) {
        badRequestProblem.withDetail(detail);
      }
      return new BadRequestProblem(badRequestProblem);
    }
  }

  public static class ForbiddenProblem extends HttpProblem {

    public static final String MESSAGE_ID = "rest.forbidden.error";

    private ForbiddenProblem(@Nonnull HttpProblem.Builder httpProblemBuilder) {
      super(httpProblemBuilder);
    }

    private static @Nonnull HttpProblem.Builder forbiddenProblemBuilder() {
      return builder()
          .withType(ProblemTypeDto.FORBIDDEN.asUri())
          .withTitle(Status.FORBIDDEN.getReasonPhrase())
          .withStatus(Response.Status.FORBIDDEN);
    }

    public static @Nonnull ForbiddenProblem of(@Nullable String detail) {
      final var forbiddenProblem = forbiddenProblemBuilder();
      if (detail != null) {
        forbiddenProblem.withDetail(detail);
      }
      return new ForbiddenProblem(forbiddenProblem);
    }

    public static @Nonnull ForbiddenProblem of(
        @Nullable String detail, @Nullable ProblemTypeDto type) {
      final var forbiddenProblem = forbiddenProblemBuilder();
      if (detail != null) {
        forbiddenProblem.withDetail(detail);
      }
      if (type != null) {
        forbiddenProblem.withType(type.asUri());
      }
      return new ForbiddenProblem(forbiddenProblem);
    }
  }

  public static class InternalProblem extends HttpProblem {

    public static final String MESSAGE_ID = "rest.internal.error";

    private InternalProblem(@Nonnull HttpProblem.Builder httpProblemBuilder) {
      super(httpProblemBuilder);
    }

    private static HttpProblem.Builder internalProblemBuilder() {
      return builder()
          .withType(ProblemTypeDto.INTERNAL_ERROR.asUri())
          .withStatus(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode());
    }

    public static @Nonnull InternalProblem of(@Nullable String detail) {
      final var internalProblem = internalProblemBuilder();
      if (detail != null) {
        internalProblem.withDetail(detail);
      }
      return new InternalProblem(internalProblem);
    }
  }
}
