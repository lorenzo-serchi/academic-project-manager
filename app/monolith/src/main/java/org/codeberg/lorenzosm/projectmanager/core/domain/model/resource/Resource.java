/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.resource;

import static java.util.Collections.emptySet;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.events.ResourceEventFactory.labelAssigned;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.events.ResourceEventFactory.labelRemoved;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.events.ResourceEventFactory.resourceArchived;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.events.ResourceEventFactory.resourceCreated;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.events.ResourceEventFactory.resourceDeleted;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.events.ResourceEventFactory.resourceMoved;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.events.ResourceEventFactory.resourceRenamed;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PostLoad;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Instant;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.DbConstraints;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.DomainAssertion;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.tree.AbstractTreeNode;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.tree.TreeNode;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.common.util.MathUtil;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.label.Label;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.events.ResourceEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.exceptions.ResourceException;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt_;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(
            name = DbConstraints.UQ_RESOURCE_NAME_PARENT_FOLDER_ID,
            columnNames = {"name", "parent_folder_id"}))
public class Resource extends AbstractTreeNode<Resource, ResourceIdExt, ResourceEvent>
    implements TreeNode<Resource> {

  public static final int MAX_DEPTH = 20;
  public static final int MAX_CHILDREN = 50;
  public static final int MAX_LABELS = 10;
  public static final int MAX_COMMENTS = 100;

  // Domain Assertions
  public static final DomainAssertion<Resource> nameChange =
      (resource, runner) -> {
        if (resource.folder && resource.folderType.isNotUserCreated()) {
          runner.addException(ResourceException::ofNonUserCreatedFolderNotRenameable);
        }
      };

  public static final @Nonnull DomainAssertion<Resource> archiving =
      (resource, runner) -> {
        if (resource.folder && resource.folderType.isNotUserCreated()) {
          runner.addException(ResourceException::ofNonUserCreatedFolderNotDeletable);
        }
        if (resource.status.isArchived()) {
          runner.addException(ResourceException::ofAlreadyArchived);
        }
      };

  public static final @Nonnull DomainAssertion<Resource> deleting =
      (resource, runner) -> {
        if (resource.folder && resource.folderType.isNotUserCreated()) {
          runner.addException(ResourceException::ofNonUserCreatedFolderNotDeletable);
        }
        if (resource.status.isDeleted()) {
          runner.addException(ResourceException::ofAlreadyDeleted);
        }
      };

  public static final DomainAssertion<Resource> moving =
      (resource, runner) -> {
        if (resource.folder && resource.folderType.isNotUserCreated()) {
          runner.addException(ResourceException::ofNonUserCreatedFolderNotMovable);
        }
      };

  public static final DomainAssertion<Resource> labelAddition =
      (resource, runner) -> {
        if (resource.labelsCount == MAX_LABELS) {
          runner.addException(ResourceException.ofLabelsLimitReached(MAX_LABELS));
        }
        if (resource.folder) {
          runner.addException(ResourceException::ofFoldersCannotHaveLabels);
        }
        if (resource.status.isDeleted()) {
          runner.addException(ResourceException::ofCannotChangeLabelsOnDeletedResource);
        }
      };

  public static final DomainAssertion<Resource> labelRemoval =
      (resource, runner) -> {
        if (resource.folder) {
          runner.addException(ResourceException::ofFoldersCannotHaveLabels);
        }
        if (resource.status.isDeleted()) {
          runner.addException(ResourceException::ofCannotChangeLabelsOnDeletedResource);
        }
      };

  @Embedded private @NotNull ResourceIdExt resourceId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Assignment assignment;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Space space;

  private boolean folder;

  @Enumerated(EnumType.STRING)
  private FolderType folderType;

  /**
   * <strong>Note</strong>: this field should always be set based on the parent class's 'name'
   * field.
   */
  @Transient private ResourceName resourceName;

  /**
   * <strong>Note</strong>: this field should always be set based on the parent class's 'path'
   * field.
   */
  @Transient private ResourcePath resourcePath;

  @Embedded private ResourceData data;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull SpaceMember creator;

  // Duplicated here in order to reduce cartesian explosion when user identifier is required.
  @Embedded
  @AttributeOverride(name = UserIdExt_.ID, column = @Column(name = "creator_user_id_ext"))
  private @NotNull UserIdExt creatorUserId;

  private @NotNull @PastOrPresent Instant createdAt;

  @ManyToOne(fetch = FetchType.LAZY)
  private Resource parentFolder;

  @Enumerated(EnumType.STRING)
  private @NotNull ResourceStatus status;

  private @PastOrPresent Instant deletedAt;

  private @PastOrPresent Instant archivedAt;

  @OneToMany(mappedBy = ResourceLabelAssignment_.RESOURCE, cascade = CascadeType.PERSIST)
  private Set<ResourceLabelAssignment> labelAssignments;

  /** <strong>Consistency note</strong>: this should not be updated directly. */
  private @PositiveOrZero byte labelsCount;

  /** <strong>Consistency note</strong>: this should not be updated directly. */
  private @PositiveOrZero short commentsCount;

  protected Resource() {}

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * space}.
   */
  private Resource(@Nonnull Builder builder) {
    super(builder.name.getText());
    resourceId = Objects.requireNonNull(builder.resourceId);
    assignment = Objects.requireNonNull(builder.assignment);
    space = assignment.getSpace();
    folder = builder.folder;
    folderType = builder.folderType;
    initializeNameAndPath();
    data = builder.data;
    creator = Objects.requireNonNull(builder.creator);
    creatorUserId = creator.getUserId();
    createdAt = Objects.requireNonNull(builder.createdAt);
    status = builder.status;
    deletedAt = null;
    archivedAt = null;
    labelAssignments = new HashSet<>();
    labelsCount = 0;
    commentsCount = 0;

    if (resourceName.isBlank() && !(folder && folderType.isRoot())) {
      throw ResourceException.ofOnlyRootCanHaveBlankName();
    }
    if (folder && data != null) {
      throw ResourceException.ofFolderCannotHaveData();
    }
    if (!folder && data == null) {
      throw ResourceException.ofFileMustHaveData();
    }
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * space}.
   */
  static @Nonnull Builder newBuilder(
      @Nonnull ResourceIdExt resourceId,
      @Nonnull Assignment assignment,
      @Nonnull ResourceName name,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    return new Builder(resourceId, assignment, creator, now).name(name);
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * space}.
   */
  static @Nonnull Resource ofArchive(
      @Nonnull ResourceIdExt resourceId,
      @Nonnull Assignment assignment,
      @Nonnull Resource root,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    return new Builder(resourceId, assignment, creator, now)
        .name(ResourceName.ARCHIVE_NAME)
        .folderType(FolderType.ARCHIVE)
        .parentFolder(root)
        .build();
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * space}.
   */
  static @Nonnull Resource ofHome(
      @Nonnull ResourceIdExt resourceId,
      @Nonnull Assignment assignment,
      @Nonnull Resource root,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    return new Builder(resourceId, assignment, creator, now)
        .name(ResourceName.HOME_NAME)
        .folderType(FolderType.HOME)
        .parentFolder(root)
        .build();
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * space}.
   */
  static @Nonnull Resource ofTrash(
      @Nonnull ResourceIdExt resourceId,
      @Nonnull Assignment assignment,
      @Nonnull Resource root,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    return new Builder(resourceId, assignment, creator, now)
        .name(ResourceName.TRASH_NAME)
        .folderType(FolderType.TRASH)
        .parentFolder(root)
        .build();
  }

  /**
   * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its {@code
   * space}.
   */
  static @Nonnull Resource ofRoot(
      @Nonnull ResourceIdExt resourceId,
      @Nonnull Assignment assignment,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    return new Builder(resourceId, assignment, creator, now)
        .name(ResourceName.ROOT_NAME)
        .folderType(FolderType.ROOT)
        .build();
  }

  public static void moveTo(
      @Nonnull Resource resource,
      @Nullable Resource targetFolder,
      @Nullable ResourceName updatedName,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Set<Resource> resourceDescendants,
      @Nullable Set<Resource> targetFolderAncestors,
      @Nonnull Instant now) {
    moving.assertFor(resource);
    if (targetFolder == null) {
      throw ResourceException.ofCannotCreateNewRoot();
    } else if (!targetFolder.folder) {
      throw ResourceException.ofOnlyFoldersCanHaveChildren();
    }
    final ResourceName oldName = resource.resourceName;
    final ResourceIdExt oldParentId = resource.parentFolder.resourceId;
    if (resource.status.isNotArchived()
        && (targetFolder.status.isArchived() || targetFolder.folderType == FolderType.ARCHIVE)) {
      archiving.assertFor(resource);
      AbstractTreeNode.moveTreeNode(
          resource,
          targetFolder,
          updatedName != null ? updatedName.asDefaultTreeNodeName() : null,
          resourceDescendants,
          targetFolder.folderType == FolderType.ARCHIVE ? emptySet() : targetFolderAncestors,
          () -> {
            resource.status = resource.status.transitionTo(ResourceStatus.ARCHIVED);
            resource.archivedAt = now;
            resource.deletedAt = null;
          });
      resource.raiseEvent(resourceArchived(resource, oldParentId, oldName, actorUserId, now));
    } else if (resource.status.isNotDeleted()
        && (targetFolder.status.isDeleted() || targetFolder.folderType == FolderType.TRASH)) {
      deleting.assertFor(resource);
      AbstractTreeNode.moveTreeNode(
          resource,
          targetFolder,
          updatedName != null ? updatedName.asDefaultTreeNodeName() : null,
          resourceDescendants,
          targetFolder.folderType == FolderType.TRASH ? emptySet() : targetFolderAncestors,
          () -> {
            resource.status = resource.status.transitionTo(ResourceStatus.DELETED);
            resource.archivedAt = null;
            resource.deletedAt = now;
          });
      resource.raiseEvent(resourceDeleted(resource, actorUserId, oldParentId, oldName, now));
    } else if (resource.status.isNotLive() && targetFolder.status.isLive()) {
      AbstractTreeNode.moveTreeNode(
          resource,
          targetFolder,
          updatedName != null ? updatedName.asDefaultTreeNodeName() : null,
          resourceDescendants,
          targetFolderAncestors,
          () -> {
            resource.status = resource.status.transitionTo(ResourceStatus.LIVE);
            resource.archivedAt = null;
            resource.deletedAt = null;
          });
    } else if (resource.status == targetFolder.status) {
      AbstractTreeNode.moveTreeNode(
          resource,
          targetFolder,
          updatedName != null ? updatedName.asDefaultTreeNodeName() : null,
          resourceDescendants,
          targetFolderAncestors);
      resource.raiseEvent(resourceMoved(resource, oldParentId, oldName, actorUserId, now));
    } else {
      throw ResourceException.ofNotMovableToTargetFolder();
    }
  }

  @Override
  public @Nonnull ResourceName getName() {
    return resourceName;
  }

  @Override
  public @Nonnull ResourcePath getPath() {
    return resourcePath;
  }

  @Override
  public @Nonnull ResourcePath getFullPath() {
    return ResourcePath.of(doGetFullPath());
  }

  @Override
  protected void syncWithParent(@Nonnull Resource parent) {
    status = status.transitionTo(parent.status);
  }

  @Override
  protected @Nonnull DomainAssertion<Resource> getChildrenAdditionAssertionInternal() {
    return (resource, runner) -> {
      // FIXME [deletion] what about tombstoned resources
      if (!folder) {
        runner.addException(ResourceException::ofOnlyFoldersCanHaveChildren);
      } else if (!folderType.isHome() && !folderType.isUserCreated()) {
        runner.addException(ResourceException.ofNotCreatableInTargetFolder(this));
      }
    };
  }

  @Override
  protected int getMaxChildren() {
    return MAX_CHILDREN;
  }

  @Override
  protected int getMaxDepth() {
    return MAX_DEPTH;
  }

  @Override
  public @Nullable Resource getParent() {
    return parentFolder;
  }

  @Override
  protected void setParent(@Nullable Resource parent) {
    if (folder && folderType.isRoot()) {
      throw ResourceException.ofRootCannotHaveParent();
    }
    if (parent != null && !parent.getSpace().equals(space)) {
      throw ResourceException.ofParentHasDifferentAssignment();
    }
    this.parentFolder = parent;
  }

  @Override
  protected @Nonnull ResourceException onMaxDepthReached(int maxDepth) {
    return ResourceException.ofDepthLimitReached(maxDepth);
  }

  @Override
  protected @Nonnull ResourceException onMaxChildrenReached(int maxChildren) {
    return ResourceException.ofChildrenLimitReached(maxChildren);
  }

  @Override
  protected @Nonnull Character getPathSeparator() {
    return ResourcePath.SEPARATOR;
  }

  @Override
  protected void onNameChanged() {
    resourceName = ResourceName.of(super.getNameInternal());
  }

  @Override
  protected void onPathChanged() {
    resourcePath = ResourcePath.of(super.getPathInternal());
  }

  /** <strong>Performance note</strong>: {@code parentFolder} is expected to be loaded. */
  public @Nullable ResourceIdExt getParentId() {
    return parentFolder != null ? parentFolder.resourceId : null;
  }

  /** <strong>Performance note</strong>: {@code parentFolder} is expected to be loaded. */
  public void changeName(
      @Nonnull ResourceName updatedName,
      @Nonnull Set<Resource> descendants,
      @Nonnull UserIdExt actorUserId,
      @Nonnull Instant now) {
    nameChange.assertFor(this);
    if (!resourceName.equals(updatedName)) {
      final ResourceName oldName = resourceName;
      moveTreeNode(
          this, parentFolder, updatedName.asDefaultTreeNodeName(), descendants, emptySet());
      raiseEvent(resourceRenamed(this, oldName, actorUserId, now));
    }
  }

  /**
   * <strong>Consistency note</strong>: the client is expected to update {@code labelsCount}.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>the {@code space} is expected to be loaded
   *   <li>the {@code label} is expected to be loaded with its {@code space}
   * </ul>
   */
  public @Nonnull ResourceLabelAssignment addLabel(@Nonnull Label label, @Nonnull Instant now) {
    final ResourceLabelAssignment resourceLabelAssignment = doAddLabel(label);
    raiseEvent(labelAssigned(resourceLabelAssignment, now));
    return resourceLabelAssignment;
  }

  /** <strong>Consistency note</strong>: the client is expected to update {@code labelsCount}. */
  public void removeLabel(@Nonnull Label label, @Nonnull Instant now) {
    labelRemoval.assertFor(this);
    raiseEvent(labelRemoved(this, label, now));
  }

  public int getCommentsCount() {
    return commentsCount;
  }

  public @Nonnull ResourceIdExt getResourceId() {
    return resourceId;
  }

  public @Nonnull Assignment getAssignment() {
    return assignment;
  }

  public @Nonnull Space getSpace() {
    return space;
  }

  public boolean isDeleted() {
    return status.isDeleted();
  }

  public boolean isArchived() {
    return status.isArchived();
  }

  public boolean isFolder() {
    return folder;
  }

  public boolean isHomeFolder() {
    return folder && folderType.isHome();
  }

  public boolean isUserCreatedFolder() {
    return doIsUserCreatedFolder();
  }

  public boolean isUserCreated() {
    return doIsUserCreatedFolder() || !folder;
  }

  private boolean doIsUserCreatedFolder() {
    return folder && folderType.isUserCreated();
  }

  public @Nullable FolderType getFolderType() {
    return folderType;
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

  // TODO [feature] folders always have a size of 0, however it may be useful to calculate and set
  //  their size (in an eventually consistent manner - making sure to debounce)
  public int getSize() {
    if (data != null) {
      return data.getSize();
    }
    return 0;
  }

  /**
   * <strong>Performance note</strong>: {@code labelAssignments} are expected to be loaded with
   * their {@code label}.
   */
  public @Nonnull Set<Label> getLabels() {
    return labelAssignments.stream()
        .map(ResourceLabelAssignment::getLabel)
        .collect(Collectors.toSet());
  }

  /**
   * Sets the {@code labels} of the resource in an all-or-nothing fashion.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code space} is expected to be loaded.
   *   <li>{@code labels} are expected to be loaded with their {@code space}.
   * </ul>
   *
   * @throws ResourceException if any of the {@code labels} could not be added.
   */
  private void setLabels(@Nonnull Set<Label> labels) {
    labelAssignments = labels.stream().map(this::doAddLabel).collect(Collectors.toSet());
    labelsCount = MathUtil.toByteExact(labelAssignments.size());
  }

  public @Nonnull SpaceMember getCreator() {
    return creator;
  }

  public @Nonnull UserIdExt getCreatorUserId() {
    return creatorUserId;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nullable Instant getDeletedAt() {
    return deletedAt;
  }

  public @Nullable Instant getArchivedAt() {
    return archivedAt;
  }

  /**
   * <strong>Consistency note</strong>: the client is expected to update {@code labelsCount}.
   *
   * <p><strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code space} is expected to be loaded
   *   <li>{@code label} is expected to be loaded with its {@code space}
   * </ul>
   *
   * @throws ResourceException if the label cannot be added
   */
  private @Nonnull ResourceLabelAssignment doAddLabel(@Nonnull Label label) {
    labelAddition.assertFor(this);
    if (!space.equals(label.getSpace())) {
      throw ResourceException.ofLabelAndResourceHaveDifferentSpace();
    }
    return new ResourceLabelAssignment(this, label);
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(resourceId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Resource resource)) {
      return false;
    }
    return Objects.equals(resourceId, resource.resourceId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Resource.class.getSimpleName() + "[", "]")
        .add("resourceId=" + resourceId)
        .toString();
  }

  @PostLoad
  private void initializeNameAndPath() {
    this.resourceName = ResourceName.of(getNameInternal());
    this.resourcePath = ResourcePath.of(getPathInternal());
  }

  private boolean isRoot() {
    return folder && folderType.isRoot();
  }

  public enum ResourceLoadableField implements EntityLoadableField {
    CREATOR,
    CREATOR_USER,
    PARENT_FOLDER,
    ASSIGNMENT,
    ASSIGNMENT_TASK,
    ASSIGNMENT_SPACE,
    SPACE,
    LABELS
  }

  public static final class Builder {

    private final ResourceIdExt resourceId;
    private final Assignment assignment;
    private final SpaceMember creator;
    private final Instant createdAt;
    private final ResourceStatus status = ResourceStatus.LIVE;
    private ResourceName name;
    private boolean folder = true;
    private FolderType folderType = FolderType.USER_CREATED;
    private ResourceData data = null;
    private Resource parentFolder = null;
    private Set<Label> labels = new HashSet<>();

    /**
     * <strong>Performance note</strong>: {@code assignment} is expected to be loaded with its
     * {@code space}.
     */
    private Builder(
        @Nonnull ResourceIdExt resourceId,
        @Nonnull Assignment assignment,
        @Nonnull SpaceMember creator,
        @Nonnull Instant now) {
      this.resourceId = resourceId;
      this.assignment = assignment;
      this.creator = creator;
      this.createdAt = now;
    }

    public Builder name(@Nullable ResourceName name) {
      this.name = name;
      return this;
    }

    public Builder folderType(@Nullable FolderType type) {
      this.data = null;
      this.folder = true;
      this.folderType = type;
      return this;
    }

    public Builder data(@Nullable ResourceData data) {
      this.data = data;
      this.folder = false;
      this.folderType = null;
      return this;
    }

    public Builder parentFolder(@Nonnull Resource parentFolder) {
      this.parentFolder = parentFolder;
      return this;
    }

    /**
     * Adds the {@code labels} to the resource in an all-or-nothing fashion. If any label could not
     * be added, then none are.
     *
     * <p><strong>Performance notes</strong>:
     *
     * <ul>
     *   <li>{@code space} is expected to be loaded.
     *   <li>{@code labels} are expected to be loaded with their {@code space}.
     * </ul>
     */
    public Builder labels(@NotNull Set<Label> labels) {
      this.labels = labels;
      return this;
    }

    public @Nonnull Resource build() {
      if (parentFolder == null && !(folder && folderType.isRoot())) {
        throw ResourceException.ofOnlyRootCannotHaveParent();
      } else if (parentFolder != null && !(folder && folderType.isRoot())) {
        throw ResourceException.ofRootCannotHaveParent();
      }
      final Resource resource = new Resource(this);
      AbstractTreeNode.moveTreeNode(resource, parentFolder, null, emptySet(), emptySet());
      resource.setLabels(labels);
      resource.raiseEvent(resourceCreated(resource, resource.getCreatedAt()));
      return resource;
    }
  }
}
