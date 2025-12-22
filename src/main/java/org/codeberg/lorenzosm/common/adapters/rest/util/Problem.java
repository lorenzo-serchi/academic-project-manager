/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.rest.util;

import io.quarkiverse.resteasy.problem.HttpProblem;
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

    private static final HttpProblem.Builder CONFLICT_PROBLEM =
        builder()
            .withType(URI.create(ROOT_DOCUMENTATION_URL + "conflict"))
            .withTitle(Response.Status.CONFLICT.getReasonPhrase())
            .withStatus(Response.Status.CONFLICT);

    public ConflictProblem() {
      super(CONFLICT_PROBLEM);
    }

    public ConflictProblem(String detail) {
      super(CONFLICT_PROBLEM.withDetail(detail));
    }
  }

  public static class NotFoundProblem extends HttpProblem {

    public static final String MESSAGE_ID = "rest.not_found.error";

    private static final HttpProblem.Builder NOT_FOUND_PROBLEM =
        builder()
            .withType(URI.create(ROOT_DOCUMENTATION_URL + "not-found"))
            .withStatus(Response.Status.NOT_FOUND);

    public NotFoundProblem(String detail) {
      super(NOT_FOUND_PROBLEM.withDetail(detail));
    }
  }

  public static class BadRequestProblem extends HttpProblem {

    public static final String MESSAGE_ID = "rest.bad_request.error";

    private static final HttpProblem.Builder BAD_REQUEST_PROBLEM =
        builder()
            .withType(URI.create(ROOT_DOCUMENTATION_URL + "bad-request"))
            .withStatus(Response.Status.BAD_REQUEST);

    public BadRequestProblem(String detail) {
      super(BAD_REQUEST_PROBLEM.withDetail(detail));
    }
  }

  public static class ForbiddenProblem extends HttpProblem {

    public static final String MESSAGE_ID = "rest.forbidden.error";

    private static final HttpProblem.Builder FORBIDDEN_PROBLEM =
        builder()
            .withType(URI.create(ROOT_DOCUMENTATION_URL + "forbidden"))
            .withStatus(Response.Status.FORBIDDEN);

    public ForbiddenProblem(@Nullable String detail, @Nullable URI type) {
      super(FORBIDDEN_PROBLEM.withDetail(detail).withType(type));
    }

    public ForbiddenProblem(@Nullable String detail) {
      super(FORBIDDEN_PROBLEM.withDetail(detail));
    }
  }

  public static class InternalProblem extends HttpProblem {

    public static final String MESSAGE_ID = "rest.internal.error";

    private static final HttpProblem.Builder INTERNAL_PROBLEM =
        builder()
            .withType(URI.create(ROOT_DOCUMENTATION_URL + "internal"))
            .withStatus(Response.Status.INTERNAL_SERVER_ERROR.getStatusCode());

    public InternalProblem(String detail) {
      super(INTERNAL_PROBLEM.withDetail(detail));
    }
  }
}
