/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.faq;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import java.util.NoSuchElementException;
import java.util.Objects;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.DbConstraints;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.BaseEntity;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqLabelAssignment.FaqLabelAssignmentId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqLabelAssignment_.FaqLabelAssignmentId_;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_FAQ_LABEL_ASSIGNMENT_FAQ_ID_LABEL_ID,
            columnNames = {"faq_id", "label_id"}))
public class FaqLabelAssignment implements BaseEntity<FaqLabelAssignmentId> {

  @EmbeddedId private @NotNull FaqLabelAssignmentId faqLabelAssignmentId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "faq_id")
  @MapsId(FaqLabelAssignmentId_.FAQ_ID)
  private @NotNull Faq faq;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "label_id")
  @MapsId(FaqLabelAssignmentId_.LABEL_ID)
  private @NotNull Label label;

  protected FaqLabelAssignment() {}

  public FaqLabelAssignment(@Nonnull Faq faq, @Nonnull Label label) {
    this.faq = Objects.requireNonNull(faq);
    this.label = Objects.requireNonNull(label);
    this.faqLabelAssignmentId = new FaqLabelAssignmentId(faq.getId(), label.getId());
  }

  public @Nonnull Faq getFaq() {
    return faq;
  }

  public @Nonnull Label getLabel() {
    return label;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(faqLabelAssignmentId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof FaqLabelAssignment that)) return false;
    return Objects.equals(faqLabelAssignmentId, that.faqLabelAssignmentId);
  }

  @Override
  public @Nullable FaqLabelAssignmentId getId() {
    return faqLabelAssignmentId;
  }

  @Override
  public @Nonnull FaqLabelAssignmentId getIdNonNull() {
    if (faqLabelAssignmentId == null) {
      throw new NoSuchElementException("Faq label assignment identifier not set");
    }
    return faqLabelAssignmentId;
  }

  @Embeddable
  public record FaqLabelAssignmentId(
      // the ids are potentially null at creation, before either Faq or Label are persisted
      @Column(name = "faq_id", nullable = false, insertable = false, updatable = false) @Nullable
          Long faqId,
      @Column(name = "label_id", nullable = false, insertable = false, updatable = false) @Nullable
          Long labelId) {}
}
