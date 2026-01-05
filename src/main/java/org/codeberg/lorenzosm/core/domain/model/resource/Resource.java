/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.resource;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKey;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.common.domain.model.events.DomainEvent;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.resource.exceptions.ResourceException;
import org.codeberg.lorenzosm.core.domain.model.resource.exceptions.ResourceExistsException;
import org.codeberg.lorenzosm.core.domain.model.resource.exceptions.ResourceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;

// TODO: ensure uniqueness of "path/name" withing a task
@Entity
public class Resource extends AggregateRoot<ResourceId, DomainEvent<ResourceId>> {

  @Embedded
  private @NotNull ResourceId resourceId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Assignment assignment;

  private boolean folder;

  @Embedded
  private @NotNull ResourceName name;

  @Embedded
  private @NotNull ResourcePath path;

  @Embedded
  private ResourceData data;

  // TODO: add a limit on the number of labels
  // FIXME: [performance] unidirectional (separate join table)
  @ManyToMany
  @JoinTable(
      name = "resource_label",
      joinColumns = @JoinColumn(name = "resource_id", nullable = false),
      inverseJoinColumns = @JoinColumn(name = "label_id", nullable = false))
  private @NotNull Set<Label> labels;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull SpaceMember creator;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  @ManyToOne(fetch = FetchType.LAZY)
  private Resource parentResource;

  @OneToMany(
      mappedBy = Resource_.PARENT_RESOURCE,
      cascade = CascadeType.ALL,
      orphanRemoval = true
  )
  @MapKey(name = Resource_.RESOURCE_ID)
  private @NotNull Map<ResourceId, Resource> childResources;

  protected Resource() {}

  private Resource(@Nonnull Builder builder) {
    resourceId = Objects.requireNonNull(builder.resourceId);
    assignment = Objects.requireNonNull(builder.assignment);
    folder = builder.folder;
    name = Objects.requireNonNull(builder.name);
    path = Objects.requireNonNull(builder.path);
    data = builder.data;
    labels = new HashSet<>(builder.labels);
    creator = Objects.requireNonNull(builder.creator);
    createdAt = Objects.requireNonNull(builder.createdAt);
    parentResource = builder.parentResource;
    childResources = new HashMap<>(builder.childResources);
  }

  public static Builder newBuilder(
      @Nonnull ResourceId resourceId,
      @Nonnull Assignment assignment,
      @Nonnull ResourceName name,
      @Nonnull ResourcePath path,
      @Nonnull SpaceMember creator) {
    return new Builder(resourceId, assignment, name, path, creator);
  }

  public void addLabels(@Nonnull Set<Label> labels) {
    this.labels.addAll(labels);
  }

  public void addLabel(@Nonnull Label label) {
    labels.add(label);
  }

  public void removeLabel(@Nonnull Label label) {
    labels.remove(label);
  }

  public void addResource(@Nonnull Resource resource) {
    if (this.equals(resource)) {
      throw ResourceException.ofCannotAddChildResourceToItself();
    }
    if (resource.parentResource != null) {
      throw ResourceException.ofCannotHaveMultipleParents();
    }
    if (childResources.get(resource.resourceId) != null) {
      throw ResourceExistsException.ofGeneric();
    }
    resource.parentResource = this;
    childResources.put(resource.resourceId, resource);
  }

  public void removeResource(@Nonnull ResourceId resourceId) {
    final Resource resource = childResources.get(resourceId);
    if (resource == null) {
      throw new ResourceNotFoundException(resourceId);
    }
    if (this.equals(resource)) {
      throw ResourceException.ofCannotRemoveResourceFromItself();
    }
    resource.parentResource = null;
    childResources.remove(resourceId);
  }

  public boolean hasParent() {
    return parentResource != null;
  }

  public @Nonnull ResourceId getResourceId() {
    return resourceId;
  }

  public @Nonnull Assignment getAssignment() {
    return assignment;
  }

  public boolean isFolder() {
    return folder;
  }

  public @Nonnull ResourceName getName() {
    return name;
  }

  public @Nonnull ResourcePath getPath() {
    return path;
  }

  public @Nullable byte[] getData() {
    if (data != null) {
      return data.getBytes();
    }
    return null;
  }

  public @Nullable String getMediaType() {
    if (data != null) {
      return data.getMediaType();
    }
    return null;
  }

  public int getSize() {
    if (data != null) {
      return data.getSize();
    }
    return 0;
  }

  public @Nonnull Set<Label> getLabels() {
    return labels;
  }

  public @Nonnull SpaceMember getCreator() {
    return creator;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nullable Resource getParentResource() {
    return parentResource;
  }

  public @Nonnull Set<Resource> getChildResources() {
    return new HashSet<>(childResources.values());
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Resource resource)) {
      return false;
    }
    return Objects.equals(resourceId, resource.resourceId);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(resourceId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Resource.class.getSimpleName() + "[", "]")
        .add("resourceId=" + resourceId)
        .toString();
  }

  public static final class Builder {

    private final ResourceId resourceId;
    private final Assignment assignment;
    private final ResourceName name;
    private final ResourcePath path;
    private final SpaceMember creator;
    private final Instant createdAt;

    private boolean folder = true;
    private ResourceData data = null;
    private Set<Label> labels = new HashSet<>();
    private Resource parentResource = null;
    private Map<ResourceId, Resource> childResources = new HashMap<>();

    private Builder(
        @Nonnull ResourceId resourceId,
        @Nonnull Assignment assignment,
        @Nonnull ResourceName name,
        @Nonnull ResourcePath path,
        @Nonnull SpaceMember creator) {
      this.resourceId = resourceId;
      this.assignment = assignment;
      this.name = name;
      this.path = path;
      this.creator = creator;
      this.createdAt = Instant.now();
    }

    public Builder folder(boolean folder) {
      this.folder = folder;
      return this;
    }

    public Builder data(@Nullable ResourceData data) {
      this.data = data;
      return this;
    }

    public Builder labels(@NotNull Set<Label> labels) {
      this.labels = labels;
      return this;
    }

    public Builder parentResource(Resource parentResource) {
      this.parentResource = parentResource;
      return this;
    }

    public Builder childResources(@NotNull Map<ResourceId, Resource> childResources) {
      this.childResources = childResources;
      return this;
    }

    public Resource build() {
      return new Resource(this);
      // TODO: raise event
    }
  }
}
