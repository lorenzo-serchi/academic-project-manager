/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.testdata.models;

import jakarta.annotation.Nonnull;
import java.util.Arrays;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.util.Pair;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestMessage;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.request.RequestStatus;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FieldGenerator;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.distributions.CategoricalDistribution;

public final class RequestModel {

  // parameters
  private static final double PUBLISHING_CONSENT_PROBABILITY = 0.7;
  private static final double ACCEPTING_PROBABILITY = 0.7;
  private static final double PENDING_PROBABILITY = 0.1;
  private static final double ACCEPTED_PROBABILITY = 0.6;
  private static final double DENIED_PROBABILITY = 0.2;
  private static final double CANCELED_PROBABILITY = 0.1;

  // distributions
  private static final CategoricalDistribution<RequestStatus> STATUS_DISTRIBUTION =
      CategoricalDistribution.of(
          Arrays.stream(RequestStatus.values())
              .map(requestStatus ->
                  new Pair<>(
                      requestStatus,
                      switch (requestStatus) {
                        case PENDING -> PENDING_PROBABILITY;
                        case ACCEPTED -> ACCEPTED_PROBABILITY;
                        case DENIED -> DENIED_PROBABILITY;
                        case CANCELED -> CANCELED_PROBABILITY;
                      }))
              .toList());

  // defaults
  private static final FieldGenerator<Boolean> DEFAULT_PUBLISHING_CONSENT =
      ctx -> ctx.sampleBernoulli(PUBLISHING_CONSENT_PROBABILITY);
  private static final FieldGenerator<RequestMessage> DEFAULT_MESSAGE =
      ctx -> RequestMessage.of(ctx.faker().lorem().maxLengthSentence(RequestMessage.MAX_LENGTH));
  private static final FieldGenerator<RequestStatus> DEFAULT_STATUS = STATUS_DISTRIBUTION::sample;
  private static final FieldGenerator<RequestMessage> DEFAULT_REASON_OF_DENIAL =
      ctx -> RequestMessage.of(ctx.faker().lorem().maxLengthSentence(RequestMessage.MAX_LENGTH));
  private static final FieldGenerator<Boolean> DEFAULT_ACCEPTING =
      ctx -> ctx.sampleBernoulli(ACCEPTING_PROBABILITY);

  private final FieldGenerator<Boolean> publishingConsent;
  private final FieldGenerator<RequestMessage> message;
  private final FieldGenerator<RequestStatus> status;
  private final FieldGenerator<RequestMessage> reasonOfDenial;
  private final FieldGenerator<Boolean> accepting;

  private RequestModel(@Nonnull Builder builder) {
    publishingConsent = Objects.requireNonNull(builder.publishingConsent);
    message = Objects.requireNonNull(builder.message);
    status = Objects.requireNonNull(builder.status);
    reasonOfDenial = Objects.requireNonNull(builder.reasonOfDenial);
    accepting = Objects.requireNonNull(builder.accepting);
  }

  public static @Nonnull Builder newBuilder() {
    return new Builder();
  }

  public static @Nonnull RequestModel ofDefault() {
    return newBuilder().build();
  }

  public static @Nonnull RequestModel ofPending() {
    return newBuilder().status(RequestStatus.PENDING).build();
  }

  public static @Nonnull RequestModel ofAccepted() {
    return newBuilder().status(RequestStatus.ACCEPTED).accepting(true).build();
  }

  public @Nonnull FieldGenerator<Boolean> publishingConsent() {
    return publishingConsent;
  }

  public @Nonnull FieldGenerator<RequestMessage> message() {
    return message;
  }

  public @Nonnull FieldGenerator<RequestStatus> status() {
    return status;
  }

  public @Nonnull FieldGenerator<RequestMessage> reasonOfDenial() {
    return reasonOfDenial;
  }

  public @Nonnull FieldGenerator<Boolean> accepting() {
    return accepting;
  }

  public static final class Builder {

    private FieldGenerator<Boolean> publishingConsent = DEFAULT_PUBLISHING_CONSENT;
    private FieldGenerator<RequestMessage> message = DEFAULT_MESSAGE;
    private FieldGenerator<RequestStatus> status = DEFAULT_STATUS;
    private FieldGenerator<RequestMessage> reasonOfDenial = DEFAULT_REASON_OF_DENIAL;
    private FieldGenerator<Boolean> accepting = DEFAULT_ACCEPTING;

    private Builder() {}

    public Builder publishingConsent(@Nonnull FieldGenerator<Boolean> publishingConsent) {
      this.publishingConsent = publishingConsent;
      return this;
    }

    public Builder message(@Nonnull FieldGenerator<RequestMessage> message) {
      this.message = message;
      return this;
    }

    public Builder status(@Nonnull FieldGenerator<RequestStatus> status) {
      this.status = status;
      return this;
    }

    public Builder status(@Nonnull RequestStatus status) {
      this.status = ctx -> status;
      return this;
    }

    public Builder reasonOfDenial(@Nonnull FieldGenerator<RequestMessage> reasonOfDenial) {
      this.reasonOfDenial = reasonOfDenial;
      return this;
    }

    public Builder accepting(@Nonnull FieldGenerator<Boolean> accepting) {
      this.accepting = accepting;
      return this;
    }

    public Builder accepting(boolean accepting) {
      this.accepting = ctx -> accepting;
      return this;
    }

    public @Nonnull RequestModel build() {
      return new RequestModel(this);
    }
  }
}
