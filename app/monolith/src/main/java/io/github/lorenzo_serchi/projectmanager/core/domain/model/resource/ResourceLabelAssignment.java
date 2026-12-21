/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resource;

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
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceLabelAssignment.ResourceLabelAssignmentId;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceLabelAssignment_.ResourceLabelAssignmentId_;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_RESOURCE_LABEL_ASSIGNMENT_RESOURCE_ID_LABEL_ID,
            columnNames = {"resource_id", "label_id"}))
public class ResourceLabelAssignment implements BaseEntity<ResourceLabelAssignmentId> {

  @EmbeddedId
  private @NotNull ResourceLabelAssignment.ResourceLabelAssignmentId resourceLabelAssignmentId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "resource_id")
  @MapsId(ResourceLabelAssignmentId_.RESOURCE_ID)
  private @NotNull Resource resource;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "label_id")
  @MapsId(ResourceLabelAssignmentId_.LABEL_ID)
  private @NotNull Label label;

  protected ResourceLabelAssignment() {}

  public ResourceLabelAssignment(@Nonnull Resource resource, @Nonnull Label label) {
    this.resource = Objects.requireNonNull(resource);
    this.label = Objects.requireNonNull(label);
    this.resourceLabelAssignmentId = new ResourceLabelAssignmentId(resource.getId(), label.getId());
  }

  public @Nonnull Label getLabel() {
    return label;
  }

  public @Nonnull Resource getResource() {
    return resource;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), resourceLabelAssignmentId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ResourceLabelAssignment that)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(resourceLabelAssignmentId, that.resourceLabelAssignmentId);
  }

  @Override
  public @Nonnull ResourceLabelAssignmentId getId() {
    return resourceLabelAssignmentId;
  }

  @Override
  public @Nonnull ResourceLabelAssignmentId getIdNonNull() {
    if (resourceLabelAssignmentId == null) {
      throw new NoSuchElementException("Resource label assignment identifier not set");
    }
    return resourceLabelAssignmentId;
  }

  @Embeddable
  public record ResourceLabelAssignmentId(
      // the ids are potentially null at creation, before either Resource or Label are persisted
      @Column(name = "resource_id", nullable = false, insertable = false, updatable = false)
          @Nullable
          Long resourceId,
      @Column(name = "label_id", nullable = false, insertable = false, updatable = false) @Nullable
          Long labelId) {}
}
