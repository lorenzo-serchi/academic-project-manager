/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree;

import static java.util.Collections.emptySet;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import java.util.UUID;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.DomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree.exceptions.TreeException;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.events.DomainEvent;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

@Entity
public class TestTreeNode
    extends AbstractTreeNode<TestTreeNode, TestTreeNodeIdExt, DomainEvent<TestTreeNodeIdExt>> {

  public static final int MAX_CHILDREN = 5;
  public static final int MAX_DEPTH = 5;

  @Embedded private @NotNull TestTreeNodeIdExt nodeId;

  @ManyToOne(fetch = FetchType.LAZY)
  private TestTreeNode parentNode;

  protected TestTreeNode() {}

  private TestTreeNode(@Nonnull TestTreeNodeIdExt nodeId, @Nonnull String name) {
    super(name);
    this.nodeId = nodeId;
    this.parentNode = null;
  }

  public static @Nonnull TestTreeNode of(@Nonnull String name, @Nullable TestTreeNode parent) {
    final TestTreeNode node =
        new TestTreeNode(TestTreeNodeIdExt.of(UUID.randomUUID().toString()), name);
    AbstractTreeNode.moveTreeNode(node, parent, null, emptySet(), emptySet());
    return node;
  }

  public @Nonnull TestTreeNodeIdExt getNodeId() {
    return nodeId;
  }

  @Override
  protected void syncWithParent(@Nonnull TestTreeNode parent) {
    // no-op
  }

  @Override
  protected @Nonnull DomainAssertion<TestTreeNode> getChildrenAdditionAssertionInternal() {
    return (node, runner) -> {
      // no-op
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
  protected @Nullable TestTreeNode getParent() {
    return parentNode;
  }

  @Override
  protected void setParent(@Nullable TestTreeNode parent) {
    parentNode = parent;
  }

  @Override
  protected @Nonnull DomainException onMaxDepthReached(int maxDepth) {
    return TreeException.ofDepthLimitReached(maxDepth);
  }

  @Override
  protected @Nonnull DomainException onMaxChildrenReached(int maxChildren) {
    return TreeException.ofNodeChildrenLimitReached(maxChildren);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), nodeId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TestTreeNode that)) return false;
    if (!super.equals(o)) return false;
    return Objects.equals(nodeId, that.nodeId);
  }
}
