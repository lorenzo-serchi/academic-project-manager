/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toSet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.MappedSuperclass;
import jakarta.validation.constraints.NotNull;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.DomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.AggregateRoot;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.EntityIdExt;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.exceptions.TreeException;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEvent;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;
import io.github.lorenzo_serchi.projectmanager.common.util.MathUtil;

/**
 * Represents a node of a tree. Defines an identifier, version, and ability to raise/hold Domain
 * Events.
 */
@MappedSuperclass
public abstract class AbstractTreeNode<
        N extends AbstractTreeNode<N, I, E>, I extends EntityIdExt, E extends DomainEvent<I>>
    extends AggregateRoot<I, E> implements TreeNode<N> {

  // FIXME [#1] due to Hibernate bytecode enhancement, if set as private, a NoSuchMethodException
  //  is thrown. The exact reason is not entirely clear. This affects other tree-related fields.
  @Embedded protected @NotNull DefaultTreeNodePath path;

  // FIXME see [#1]
  @Embedded protected @NotNull DefaultTreeNodeName name;

  private byte childrenCount;

  private byte depth;

  @AttributeOverride(
      name = DefaultTreeNodePath_.PATH_TEXT,
      column =
          @Column(
              name = "full_path",
              insertable = false,
              updatable = false,
              columnDefinition = "ltree",
              length = DefaultTreeNodePath.MAX_LENGTH))
  private DefaultTreeNodePath fullPath;

  protected AbstractTreeNode() {}

  protected AbstractTreeNode(@Nonnull String name) {
    this.path = DefaultTreeNodePath.ofEmpty();
    this.name = DefaultTreeNodeName.of(name);
    this.childrenCount = 0;
    this.depth = 0;
  }

  protected static <
          N extends AbstractTreeNode<N, I, E>, I extends EntityIdExt, E extends DomainEvent<I>>
      void moveTreeNode(
          @Nonnull N node,
          @Nullable N targetNode,
          @Nullable DefaultTreeNodeName updatedName,
          @Nonnull Set<N> nodeDescendants,
          @Nullable Set<N> targetNodeAncestors) {
    moveTreeNode(node, targetNode, updatedName, nodeDescendants, targetNodeAncestors, null);
  }

  protected static <
          N extends AbstractTreeNode<N, I, E>, I extends EntityIdExt, E extends DomainEvent<I>>
      void moveTreeNode(
          @Nonnull N node,
          @Nullable N targetParent,
          @Nullable DefaultTreeNodeName updatedName,
          @Nonnull Set<N> nodeDescendants,
          @Nullable Set<N> targetParentAncestors,
          @Nullable Runnable afterDetachCallback) {
    detachNode(node);
    if (afterDetachCallback != null) {
      afterDetachCallback.run();
    }
    if (updatedName != null) {
      ((AbstractTreeNode<N, I, E>) node).changeName(updatedName);
    }
    if (targetParent != null && targetParentAncestors == null) {
      throw new IllegalArgumentException("Target parent ancestors cannot be null");
    }
    attachNode(node, targetParent, nodeDescendants, targetParentAncestors);
  }

  protected static <
          N extends AbstractTreeNode<N, I, E>, I extends EntityIdExt, E extends DomainEvent<I>>
      void synchronize(@Nonnull AbstractTreeNode<N, I, E> node, @Nonnull Set<N> descendants) {
    node.synchronizeDescendants(node.getParent(), descendants);
  }

  private static <
          N extends AbstractTreeNode<N, I, E>, I extends EntityIdExt, E extends DomainEvent<I>>
      void attachNode(
          @Nonnull N node,
          @Nullable N targetNode,
          @Nonnull Set<N> nodeDescendants,
          @Nullable Set<N> targetNodeAncestors) {
    ((AbstractTreeNode<N, I, E>) node).setParentInternal(targetNode, nodeDescendants);
    if (targetNode != null) {
      ((AbstractTreeNode<N, I, E>) targetNode)
          .addChild(node, nodeDescendants, Objects.requireNonNull(targetNodeAncestors));
    }
  }

  /** Detaches the {@code node} from its parent. */
  private static <
          N extends AbstractTreeNode<N, I, E>, I extends EntityIdExt, E extends DomainEvent<I>>
      void detachNode(@Nonnull N node) {
    if (node.getParent() != null) {
      ((AbstractTreeNode<N, I, E>) node.getParent()).childrenCount--;
      node.setParent(null);
    }
  }

  private static <
          N extends AbstractTreeNode<N, I, E>, I extends EntityIdExt, E extends DomainEvent<I>>
      byte getHeight(@Nonnull N node, @Nonnull Set<N> descendants) {
    final byte min = ((AbstractTreeNode<N, I, E>) node).depth;
    final byte max =
        Stream.concat(Stream.of(node), descendants.stream())
            .max(Comparator.comparingInt(n -> ((AbstractTreeNode<N, I, E>) n).depth))
            .map(n -> ((AbstractTreeNode<N, I, E>) n).depth)
            .orElse(min);
    return MathUtil.toByteExact(max - min + 1);
  }

  /**
   * @return {@code true} iff {@code other} is strictly a descendant of this node.
   */
  public boolean isDescendantOf(@Nonnull N other) {
    return !other.doGetFullPath().equals(this.doGetFullPath())
        && other.doGetFullPath().isPrefixOf(this.doGetFullPath());
  }

  @Override
  public @Nonnull TreeNodeName getName() {
    return name;
  }

  @Override
  public byte getChildrenCount() {
    return childrenCount;
  }

  @Override
  public byte getDepth() {
    return depth;
  }

  @Override
  public @Nonnull TreeNodePath getPath() {
    return path;
  }

  @Override
  public @Nonnull TreeNodePath getFullPath() {
    return doGetFullPath();
  }

  @Override
  public @Nonnull DomainCapability canAddChild() {
    return DomainCapability.fromDomainAssertion(getChildrenAdditionAssertion(), self());
  }

  protected final @Nonnull DefaultTreeNodePath doGetFullPath() {
    return fullPath != null
        ? fullPath
        : DefaultTreeNodePath.from(path, getPathSeparator()).append(name).build();
  }

  /** Used to keep invariants consistent within a subtree when its root changes parent. */
  protected abstract void syncWithParent(@Nonnull N parent);

  protected abstract @Nonnull DomainAssertion<N> getChildrenAdditionAssertionInternal();

  protected abstract int getMaxChildren();

  protected abstract int getMaxDepth();

  protected abstract @Nullable N getParent();

  protected abstract void setParent(@Nullable N parent);

  protected abstract @Nonnull DomainException onMaxDepthReached(int maxDepth);

  protected abstract @Nonnull DomainException onMaxChildrenReached(int maxChildren);

  protected @Nullable Character getPathSeparator() {
    return null;
  }

  protected void onNameChanged() {
    // no-op by default
  }

  protected void onPathChanged() {
    // no-op by default
  }

  @SuppressWarnings("unchecked")
  protected final @Nonnull N self() {
    return (N) this;
  }

  protected final @Nonnull DefaultTreeNodeName getNameInternal() {
    return name;
  }

  protected final @Nonnull DefaultTreeNodePath getPathInternal() {
    return path;
  }

  private void addChild(
      @Nonnull N child, @Nonnull Set<N> childDescendants, @Nonnull Set<N> ancestors) {
    getChildrenAdditionAssertion().assertFor(self());
    if (child.equals(this) || ancestors.contains(child)) {
      throw TreeException.ofCycleNotAllowed();
    }
    if (depth + getHeight(child, childDescendants) >= getMaxDepth()) {
      throw onMaxDepthReached(getMaxDepth());
    }
    childrenCount++;
  }

  private void setParentInternal(@Nullable N parent, @Nonnull Set<N> childDescendants) {
    setParent(parent);
    synchronizeDescendants(parent, childDescendants);
  }

  private void synchronizeDescendants(@Nullable N parent, @Nonnull Set<N> childDescendants) {
    final List<Set<N>> nodesByIncreasingDepth =
        Stream.concat(Stream.of(self()), childDescendants.stream())
            .collect(groupingBy(AbstractTreeNode::getDepth, TreeMap::new, toSet()))
            .values()
            .stream()
            .toList();
    N childParent = parent;
    for (Set<N> nodesAtDepthD : nodesByIncreasingDepth) {
      for (AbstractTreeNode<N, I, E> child : nodesAtDepthD) {
        child.depth = childParent != null ? (byte) (childParent.getDepth() + 1) : 0;
        child.changePath(
            childParent != null
                ? DefaultTreeNodePath.from(childParent, getPathSeparator()).build()
                : DefaultTreeNodePath.ofEmpty());
        if (childParent != null) {
          child.syncWithParent(childParent);
        }
      }
      childParent = nodesAtDepthD.stream().findAny().orElse(null);
    }
  }

  private @Nonnull DomainAssertion<N> getChildrenAdditionAssertion() {
    return (node, runner) -> {
      if (depth == getMaxDepth()) {
        runner.addException(onMaxDepthReached(getMaxDepth()));
      }
      if (childrenCount == getMaxChildren()) {
        runner.addException(onMaxChildrenReached(getMaxChildren()));
      }
      getChildrenAdditionAssertionInternal().runWith(node, runner);
    };
  }

  private void changeName(@Nonnull DefaultTreeNodeName updatedName) {
    if (!name.equals(updatedName)) {
      name = updatedName;
      onNameChanged();
    }
  }

  private void changePath(@Nonnull DefaultTreeNodePath updatedPath) {
    if (!path.equals(updatedPath)) {
      path = updatedPath;
      onPathChanged();
    }
  }
}
