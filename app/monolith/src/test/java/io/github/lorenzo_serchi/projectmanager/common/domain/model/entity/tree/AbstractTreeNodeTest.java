/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.domain.model.entity.tree;

import static java.util.stream.Collectors.toMap;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.util.SeededTest;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import org.junit.jupiter.api.Test;

public class AbstractTreeNodeTest extends SeededTest {

  private static final int NODES_COUNT = 15;
  private static final Function<GenerationContext, String> NODE_NAME_GENERATOR =
      ctx -> ctx.faker().word().noun() + "_" + ctx.faker().number().digits(10);

  @Test
  void correctly_classifies_descendants() {
    // Given
    final GenerationContext ctx = GenerationContext.ofDefault();

    // a hierarchy of nodes
    final Set<TestTreeNode> nodes = new HashSet<>();
    for (int i = 0; i < NODES_COUNT; i++) {
      final TestTreeNode node =
          TestTreeNode.of(
              NODE_NAME_GENERATOR.apply(ctx),
              !nodes.isEmpty() && ctx.sampleBernoulli(0.5)
                  ? ctx.faker()
                      .options()
                      .option(
                          nodes.stream()
                              .sorted(Comparator.comparing(n -> n.getNodeId().toString()))
                              .toArray(TestTreeNode[]::new))
                  : null);
      nodes.add(node);
    }

    // collect each node's ancestors
    final Map<TestTreeNode, Set<TestTreeNode>> ancestorsByNode =
        nodes.stream().collect(toMap(Function.identity(), ignored -> new HashSet<>()));
    for (TestTreeNode node : nodes) {
      TestTreeNode ancestor = node.getParent();
      while (ancestor != null) {
        ancestorsByNode.get(node).add(ancestor);
        ancestor = ancestor.getParent();
      }
    }

    // Then
    // a node is correctly classified as a descendant when it is
    for (Map.Entry<TestTreeNode, Set<TestTreeNode>> ancestorByNode : ancestorsByNode.entrySet()) {
      final TestTreeNode node = ancestorByNode.getKey();
      for (TestTreeNode ancestor : ancestorByNode.getValue()) {
        assertThat(node.isDescendantOf(ancestor)).isTrue();
      }
    }
    // a node is correctly classified as not a descendant when it isn't...
    for (Map.Entry<TestTreeNode, Set<TestTreeNode>> ancestorByNode : ancestorsByNode.entrySet()) {
      final TestTreeNode node = ancestorByNode.getKey();
      final Set<TestTreeNode> ancestors = ancestorByNode.getValue();
      final Set<TestTreeNode> everyOtherNodes =
          nodes.stream()
              .filter(n -> !n.equals(node) && !ancestors.contains(n))
              .collect(Collectors.toSet());
      for (TestTreeNode otherNode : everyOtherNodes) {
        assertThat(node.isDescendantOf(otherNode)).isFalse();
      }
    }
    // ... including when comparing the node with itself
    for (TestTreeNode node : nodes) {
      assertThat(node.isDescendantOf(node)).isFalse();
    }
  }
}
