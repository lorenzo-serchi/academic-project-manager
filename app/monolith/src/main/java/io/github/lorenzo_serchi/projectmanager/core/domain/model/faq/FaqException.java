/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.faq;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public class FaqException extends DomainException {

  private final FaqError faqError;

  private FaqException(@Nonnull FaqError faqError, Serializable... args) {
    super(faqError, args);
    this.faqError = faqError;
  }

  public static @Nonnull FaqException ofNotFound(@Nonnull FaqIdExt faqId) {
    return new FaqException(FaqError.NOT_FOUND, faqId.toString());
  }

  public static @Nonnull FaqException ofNotFound(@Nonnull String faqIdString) {
    return new FaqException(FaqError.NOT_FOUND, faqIdString);
  }

  public static @Nonnull FaqException ofQuestionAlreadyExistsInSpace() {
    return new FaqException(FaqError.EXISTS_WITH_QUESTION);
  }

  public static @Nonnull FaqException ofAlreadyTombstoned() {
    return new FaqException(FaqError.ALREADY_TOMBSTONED);
  }

  public static @Nonnull FaqException ofAlreadyDrafted() {
    return new FaqException(FaqError.ALREADY_DRAFTED);
  }

  public static @Nonnull FaqException ofAlreadyNotDrafted() {
    return new FaqException(FaqError.ALREADY_NOT_DRAFTED);
  }

  public static @Nonnull FaqException ofLabelAlreadyAssigned() {
    return new FaqException(FaqError.LABEL_ALREADY_ASSIGNED);
  }

  public static @Nonnull FaqException ofLabelsLimitReached(int labelsLimit) {
    return new FaqException(FaqError.LABELS_LIMIT_REACHED, labelsLimit);
  }

  public static @Nonnull FaqException ofLabelAndFaqHaveDifferentSpace() {
    return new FaqException(FaqError.LABEL_AND_FAQ_BELONG_TO_DIFFERENT_SPACES);
  }

  @Override
  public @Nonnull FaqError domainError() {
    return faqError;
  }

  /** Errors that may occur in the context of a FAQ. */
  public enum FaqError implements DomainError {
    /** The FAQ could not be found. */
    NOT_FOUND("faq.not_found"),

    /** FAQ with the given question already exists in the space. */
    EXISTS_WITH_QUESTION("faq.question_exists"),

    /** FAQ is already tombstoned. */
    ALREADY_TOMBSTONED("faq.already_tombstoned"),

    /** FAQ is already drafted. */
    ALREADY_DRAFTED("faq.already_drafted"),

    /** FAQ is already not drafted. */
    ALREADY_NOT_DRAFTED("faq.already_not_drafted"),

    /** A label has already been assigned to the FAQ. */
    LABEL_ALREADY_ASSIGNED("faq.label_already_assigned"),

    /** The limit for the number of assignable labels to a FAQ has been reached. */
    LABELS_LIMIT_REACHED("faq.labels_limit_reached"),

    /** The label and FAQ belong to different spaces. */
    LABEL_AND_FAQ_BELONG_TO_DIFFERENT_SPACES("faq.label_and_faq_belong_to_different_spaces");

    private final String errorId;

    FaqError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
