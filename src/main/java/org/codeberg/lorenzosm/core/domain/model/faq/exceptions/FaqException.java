/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.faq.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;
import org.codeberg.lorenzosm.core.domain.model.label.LabelId;

public class FaqException extends DomainException {

  private final FaqError faqError;

  protected FaqException(@Nonnull FaqError faqError, Serializable... args) {
    super(faqError, args);
    this.faqError = faqError;
  }

  @Override
  public @Nonnull FaqError domainError() {
    return faqError;
  }

  public static @Nonnull FaqException ofLabelAlreadyAssigned(@Nonnull LabelId labelId) {
    return new FaqException(FaqError.LABEL_ALREADY_ASSIGNED, labelId.asString());
  }

  public static @Nonnull FaqException ofLabelLimitReached(int labelLimit) {
    return new FaqException(FaqError.LABEL_LIMIT_REACHED, labelLimit);
  }

  public static @Nonnull FaqException ofLabelAndFaqHaveDifferentSpace() {
    return new FaqException(FaqError.LABEL_AND_FAQ_HAVE_DIFFERENT_SPACE);
  }

  public enum FaqError implements DomainError {
    /** A label has already been assigned to the faq. */
    LABEL_ALREADY_ASSIGNED("faq.label_already_assigned"),

    /** The limit for the number of assignable labels to a faq has been reached. */
    LABEL_LIMIT_REACHED("faq.label_limit_reached"),

    /** The label and faq belong to different spaces. */
    LABEL_AND_FAQ_HAVE_DIFFERENT_SPACE("faq.label_and_faq_have_different_space");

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
