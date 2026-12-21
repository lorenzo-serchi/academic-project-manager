/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.adapters.rest.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import java.util.Arrays;
import java.util.List;

public class RestException extends RuntimeException {

  private final RestError restError;
  private final List<Serializable> args;

  private RestException(@Nonnull RestError restError, @Nonnull Serializable... args) {
    this.restError = restError;
    this.args = Arrays.asList(args);
  }

  public static @Nonnull RestException ofImmutableField(@Nonnull String fieldName) {
    return new RestException(RestError.IMMUTABLE_FIELD, fieldName);
  }

  public static @Nonnull RestException ofCannotSetNonExistentField(@Nonnull String fieldName) {
    return new RestException(RestError.CANNOT_SET_NON_EXISTENT_FIELD, fieldName);
  }

  public static @Nonnull RestException ofFieldCanOnlyBeSetToNull(@Nonnull String fieldName) {
    return new RestException(RestError.FIELD_CAN_ONLY_BE_SET_TO_NULL, fieldName);
  }

  public static @Nonnull RestException ofFieldCannotBeSetToNull(@Nonnull String fieldName) {
    return new RestException(RestError.FIELD_CANNOT_BE_SET_TO_NULL, fieldName);
  }

  public static @Nonnull RestException ofFieldCannotBeSetToValue(
      @Nonnull String fieldName, @Nonnull Object value) {
    return new RestException(
        RestError.FIELD_CANNOT_BE_SET_TO_REQUESTED_VALUE, fieldName, value.toString());
  }

  public static @Nonnull RestException ofPatchMustBeAnObject() {
    return new RestException(RestError.PATCH_MUST_BE_AN_OBJECT);
  }

  public static @Nonnull RestException ofMandatoryField(@Nonnull String fieldName) {
    return new RestException(RestError.MANDATORY_FIELD, fieldName);
  }

  public static @Nonnull RestException ofExpiredCursor() {
    return new RestException(RestError.EXPIRED_CURSOR);
  }

  public @Nonnull String errorId() {
    return restError.errorId;
  }

  public @Nonnull Object[] args() {
    return args.toArray();
  }

  public enum RestError {
    IMMUTABLE_FIELD("rest.bad_request.immutable_field"),

    CANNOT_SET_NON_EXISTENT_FIELD("rest.bad_request.cannot_set_non_existent_field"),

    FIELD_CAN_ONLY_BE_SET_TO_NULL("rest.bad_request.field_can_only_be_set_to_null"),

    FIELD_CANNOT_BE_SET_TO_NULL("rest.bad_request.field_cannot_be_set_to_null"),

    FIELD_CANNOT_BE_SET_TO_REQUESTED_VALUE(
        "rest.bad_request.field_cannot_be_set_to_requested_value"),

    PATCH_MUST_BE_AN_OBJECT("rest.bad_request.patch_must_be_an_object"),

    MANDATORY_FIELD("rest.bad_request.mandatory_field"),

    EXPIRED_CURSOR("rest.bad_request.cursor_expired");

    private final String errorId;

    RestError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
