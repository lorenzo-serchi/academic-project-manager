/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.resource;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKey;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.NamedSubgraph;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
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
import org.codeberg.lorenzosm.common.domain.model.repositories.EntityLoadStrategy;
import org.codeberg.lorenzosm.common.domain.model.repositories.NoLoadStrategyException;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.resource.exceptions.ResourceException;
import org.codeberg.lorenzosm.core.domain.model.resource.exceptions.ResourceExistsException;
import org.codeberg.lorenzosm.core.domain.model.resource.exceptions.ResourceNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId_;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"path", "name", "assignment_id"}))
@NamedEntityGraph(
    name = Resource.WITH_CHILDREN_AND_CREATOR,
    attributeNodes = {
      @NamedAttributeNode(value = "childResources"),
      @NamedAttributeNode(value = "creator", subgraph = "creatorUser"),
    },
    subgraphs =
        @NamedSubgraph(name = "creatorUser", attributeNodes = @NamedAttributeNode(value = "user")))
@NamedEntityGraph(
    name = Resource.WITH_PARENT_AND_ASSIGNMENT_AND_CREATOR,
    attributeNodes = {
      @NamedAttributeNode(value = "parentFolder"),
      @NamedAttributeNode(value = "assignment"),
      @NamedAttributeNode(value = "creator", subgraph = "creatorUser")
    },
    subgraphs =
        @NamedSubgraph(name = "creatorUser", attributeNodes = @NamedAttributeNode(value = "user")))
public class Resource extends AggregateRoot<ResourceId, DomainEvent<ResourceId>> {

  static final String WITH_CHILDREN_AND_CREATOR = "graph.Resource.withChildrenAndCreator";
  static final String WITH_PARENT_AND_ASSIGNMENT_AND_CREATOR =
      "graph.Resource.withParentAndAssignmentAndCreator";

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
  @ManyToMany
  @JoinTable(
      name = "resource_label",
      joinColumns = @JoinColumn(name = "resource_id", nullable = false),
      inverseJoinColumns = @JoinColumn(name = "label_id", nullable = false))
  private @NotNull Set<Label> labels;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull SpaceMember creator;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserId_.ID, column = @Column(name = "creator_user_id_ext"))
  private @NotNull UserId creatorUserId;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  @ManyToOne(fetch = FetchType.LAZY)
  private Resource parentFolder;

  @OneToMany(mappedBy = Resource_.PARENT_FOLDER, cascade = CascadeType.ALL, orphanRemoval = true)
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
    creatorUserId = creator.getUserId();
    createdAt = Objects.requireNonNull(builder.createdAt);
    parentFolder = builder.parentFolder;
    childResources = new HashMap<>(builder.childResources);
  }

  public static Builder newBuilder(
      @Nonnull ResourceId resourceId,
      @Nonnull Assignment assignment,
      @Nonnull ResourceName name,
      @Nonnull SpaceMember creator) {
    return new Builder(resourceId, assignment, name, creator);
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
    if (!_isFolder()) {
      throw ResourceException.ofOnlyAFolderCanHaveChildren();
    }
    if (this.equals(resource)) {
      throw ResourceException.ofCannotAddChildResourceToItself();
    }
    if (resource.parentFolder != null) {
      throw ResourceException.ofCannotHaveMultipleParents();
    }
    if (childResources.get(resource.resourceId) != null) {
      throw ResourceExistsException.ofGeneric();
    }
    resource.parentFolder = this;
    resource.path = ResourcePath.from(this, resource._isFolder());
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
    resource.parentFolder = null;
    resource.path = null;
    childResources.remove(resourceId);
  }

  public boolean hasParent() {
    return parentFolder != null;
  }

  public @Nonnull ResourceId getResourceId() {
    return resourceId;
  }

  public @Nonnull Assignment getAssignment() {
    return assignment;
  }

  public boolean isFolder() {
    return _isFolder();
  }

  private boolean _isFolder() {
    return folder;
  }

  public @Nonnull ResourceName getName() {
    return name;
  }

  /** This is null when the resource is not associated with any file-system. */
  public @Nullable ResourcePath getPath() {
    return path;
  }

  public @Nonnull ResourcePath getPathNonNull() {
    return Objects.requireNonNull(path);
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

  public @Nonnull UserId getCreatorUserId() {
    return creatorUserId;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nullable Resource getParentFolder() {
    return parentFolder;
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

  public enum LoadStrategy implements EntityLoadStrategy<Resource> {
    /** Load the resource alongside its children, and its creator (with user). */
    LOAD_WITH_CHILDREN_RESOURCES_AND_CREATOR(WITH_CHILDREN_AND_CREATOR),

    // FIXME: [performance] a lot of joins, a lot of likely unused columns
    /**
     * Load the resource alongside:
     *
     * <ul>
     *   <li><strong>parent folder</strong>: with its creator (and user).
     *   <li><strong>assignment</strong>: with task
     *   <li><strong>creator</strong>: with user
     * </ul>
     */
    LOAD_WITH_PARENT_AND_ASSIGNMENT_AND_CREATOR(WITH_PARENT_AND_ASSIGNMENT_AND_CREATOR);

    private final String strategyId;

    LoadStrategy(@Nonnull String strategyId) {
      this.strategyId = strategyId;
    }

    @Override
    public @Nonnull String strategyId() throws NoLoadStrategyException {
      return strategyId;
    }
  }

  public static final class Builder {

    private final ResourceId resourceId;
    private final Assignment assignment;
    private final ResourceName name;
    private final SpaceMember creator;
    private final Instant createdAt;

    private boolean folder = true;
    private ResourcePath path = ResourcePath.ROOT_PATH;
    private ResourceData data = null;
    private Set<Label> labels = new HashSet<>();
    private Resource parentFolder = null;
    private Map<ResourceId, Resource> childResources = new HashMap<>();

    private Builder(
        @Nonnull ResourceId resourceId,
        @Nonnull Assignment assignment,
        @Nonnull ResourceName name,
        @Nonnull SpaceMember creator) {
      this.resourceId = resourceId;
      this.assignment = assignment;
      this.name = name;
      this.creator = creator;
      this.createdAt = Instant.now();
    }

    public Builder data(@Nullable ResourceData data) {
      this.data = data;
      this.folder = false;
      return this;
    }

    public Builder labels(@NotNull Set<Label> labels) {
      this.labels = labels;
      return this;
    }

    public Builder parentFolder(@Nonnull Resource parentFolder) {
      this.parentFolder = parentFolder;
      return this;
    }

    public Builder childResources(@NotNull Map<ResourceId, Resource> childResources) {
      this.childResources = childResources;
      return this;
    }

    public Resource build() {
      if (parentFolder != null) {
        this.path = ResourcePath.from(parentFolder, folder);
      }
      return new Resource(this);
      // TODO: raise event
    }
  }
}
