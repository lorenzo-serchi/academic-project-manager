/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.util;

import io.quarkiverse.resteasy.problem.HttpProblem;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.ws.rs.core.Response;
import java.net.URI;

/*
 * FIXME: [portability] this uses a Quarkus specific extension.
 * see: https://quarkus.io/extensions/io.quarkiverse.resteasy-problem/quarkus-resteasy-problem/
 */

/* Factory for RFC 9457 problems. */
public final class Problem {

  private static final String ROOT_DOCUMENTATION_URL = "https://example.org/probs/";

  private Problem() {}

  public static class ConflictProblem extends HttpProblem {

    public static final String MESSAGE_ID = "rest.conflict.error";

    public ConflictProblem(@Nonnull HttpProblem.Builder httpProblemBuilder) {
      super(httpProblemBuilder);
    }

    private static HttpProblem.Builder conflictProblemBuilder() {
      return builder()
          .withType(URI.create(ROOT_DOCUMENTATION_URL + "conflict"))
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
  }

  public static class NotFoundProblem extends HttpProblem {

    public static final String MESSAGE_ID = "rest.not_found.error";

    private NotFoundProblem(@Nonnull HttpProblem.Builder httpProblemBuilder) {
      super(httpProblemBuilder);
    }

    private static HttpProblem.Builder notFoundProblemBuilder() {
      return builder()
          .withType(URI.create(ROOT_DOCUMENTATION_URL + "not-found"))
          .withStatus(Response.Status.NOT_FOUND);
    }

    public static @Nonnull NotFoundProblem of(@Nullable String detail) {
      final var notFoundProblem = notFoundProblemBuilder();
      if (detail != null) {
        notFoundProblem.withDetail(detail);
      }
      return new NotFoundProblem(notFoundProblem);
    }
  }

  public static class BadRequestProblem extends HttpProblem {

    public static final String MESSAGE_ID = "rest.bad_request.error";

    private BadRequestProblem(@Nonnull HttpProblem.Builder httpProblemBuilder) {
      super(httpProblemBuilder);
    }

    private static @Nonnull HttpProblem.Builder badRequestProblemBuilder() {
      return builder()
          .withType(URI.create(ROOT_DOCUMENTATION_URL + "bad-request"))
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
          .withType(URI.create(ROOT_DOCUMENTATION_URL + "forbidden"))
          .withStatus(Response.Status.FORBIDDEN);
    }

    public static @Nonnull ForbiddenProblem of(@Nullable String detail, @Nullable URI type) {
      final var forbiddenProblem = forbiddenProblemBuilder();
      if (detail != null) {
        forbiddenProblem.withDetail(detail);
      }
      if (type != null) {
        forbiddenProblem.withType(type);
      }
      return new ForbiddenProblem(forbiddenProblem);
    }

    public static @Nonnull ForbiddenProblem of(@Nullable String detail) {
      final var forbiddenProblem = forbiddenProblemBuilder();
      if (detail != null) {
        forbiddenProblem.withDetail(detail);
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
          .withType(URI.create(ROOT_DOCUMENTATION_URL + "internal"))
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
