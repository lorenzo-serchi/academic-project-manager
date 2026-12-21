/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.common.util;

import static java.util.stream.Collectors.toMap;

import jakarta.annotation.Nonnull;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Queue;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/** Represents a directed acyclic graph (DAG). */
public final class Dag<T> {

  private final Map<T, Set<T>> adj;
  private final Map<T, Long> inDegree;
  private List<T> cachedTopologicalOrder;

  private Dag(@Nonnull Map<T, Set<T>> adj) {
    this.adj = new HashMap<>(adj);
    this.inDegree =
        adj.entrySet().stream()
            .collect(
                toMap(
                    Entry::getKey,
                    adjRow ->
                        adj.values().stream()
                            .filter(outNeighbors -> outNeighbors.contains(adjRow.getKey()))
                            .count()));
    this.cachedTopologicalOrder = null;
  }

  public static <T> @Nonnull Dag<T> fromNodes(@Nonnull Set<T> nodes) {
    return new Dag<>(nodes.stream().collect(toMap(u -> u, u -> new HashSet<>())));
  }

  public static <T> @Nonnull Dag<T> fromNodes(
      @Nonnull List<T> nodes, @Nonnull Function<T, Set<T>> outNeighborsSupplier) {
    return fromNodes(new HashSet<>(nodes), outNeighborsSupplier);
  }

  public static <T> @Nonnull Dag<T> fromNodes(
      @Nonnull Set<T> nodes, @Nonnull Function<T, Set<T>> outNeighborsSupplier) {
    final Dag<T> dag = new Dag<>(nodes.stream().collect(toMap(u -> u, u -> new HashSet<>())));
    for (T u : dag.adj.keySet()) {
      for (T outNeighbor : outNeighborsSupplier.apply(u)) {
        dag.addEdge(u, outNeighbor);
      }
    }
    return dag;
  }

  public static <T> @Nonnull Dag<T> copyOf(@Nonnull Dag<T> dag) {
    return new Dag<>(dag.adj);
  }

  /** Returns a topological order of the nodes of this DAG. */
  public @Nonnull List<T> getTopologicalOrder() {
    if (cachedTopologicalOrder == null) {
      cachedTopologicalOrder = runKahn();
    }
    return cachedTopologicalOrder;
  }

  public boolean contains(@Nonnull T u) {
    return adj.containsKey(u);
  }

  public @Nonnull Set<List<T>> getPaths(@Nonnull T source, @Nonnull Predicate<T> targetPredicate) {
    return doGetPaths(source, targetPredicate);
  }

  public @Nonnull Dag<T> addEdge(@Nonnull T u, @Nonnull T v) {
    return doAddEdge(u, v);
  }

  public @Nonnull Dag<T> removeEdge(@Nonnull T u, @Nonnull T v) {
    return doRemoveEdge(u, v);
  }

  /**
   * Removes the node {@code v} from this DAG.
   *
   * @throws IllegalArgumentException if {@code v} is not in the DAG or its in-degree is greater
   *     than 0.
   */
  public void remove(@Nonnull T v) {
    final Long result = inDegree.get(v);
    if (result == null) {
      throw new IllegalArgumentException("Node " + v + " is not in the DAG.");
    } else if (result > 0) {
      throw new IllegalArgumentException(
          "Node "
              + v
              + " cannot be removed from the DAG. It has an in-degree greater than 0 ("
              + result
              + ").");
    } else {
      adj.remove(v);
      inDegree.remove(v);
      cachedTopologicalOrder = null;
    }
  }

  private long getEdgesCount() {
    return adj.values().stream().mapToLong(Set::size).sum();
  }

  private @Nonnull Dag<T> doRemoveEdge(@Nonnull T u, @Nonnull T v) {
    final Set<T> adjRow = adj.get(u);
    if (adjRow != null && adjRow.remove(v)) {
      cachedTopologicalOrder = null;
      inDegree.put(v, inDegree.get(v) - 1);
    }
    return this;
  }

  private @Nonnull Dag<T> doAddEdge(@Nonnull T u, @Nonnull T v) {
    if (adj.entrySet().stream()
        .anyMatch(adjRow -> adjRow.getKey().equals(v) && adjRow.getValue().contains(u))) {
      throw new IllegalStateException("Cycle detected.");
    }
    if (adj.get(u).add(v)) {
      cachedTopologicalOrder = null;
      inDegree.put(v, inDegree.get(v) + 1);
    }
    return this;
  }

  /**
   * Returns a topological order defined by this DAG.
   *
   * <p>(see: <a href="https://en.wikipedia.org/wiki/Topological_sorting#Kahn's_algorithm">Kahn's
   * Algorithm</a>)
   */
  private @Nonnull List<T> runKahn() {
    final Dag<T> dag = Dag.copyOf(this);
    final List<T> result = new ArrayList<>();
    final Queue<T> sources =
        dag.inDegree.entrySet().stream()
            .filter(v -> v.getValue() == 0)
            .map(Entry::getKey)
            .collect(Collectors.toCollection(ArrayDeque::new));
    while (!sources.isEmpty()) {
      final T n = sources.poll();
      result.add(n);
      for (T m : dag.adj.get(n)) {
        dag.doRemoveEdge(n, m);
        if (dag.inDegree.get(m) == 0) {
          sources.add(m);
        }
      }
    }
    if (dag.getEdgesCount() > 0) {
      throw new IllegalStateException("Cycle detected.");
    } else {
      return result;
    }
  }

  /** Returns the set of reachable nodes from {@code s}. */
  private @Nonnull Set<T> dfsVisit(@Nonnull T s) {
    final Deque<T> stack = new ArrayDeque<>(List.of(s));
    final Set<T> reachable = new HashSet<>();
    while (!stack.isEmpty()) {
      final T u = stack.pop();
      reachable.add(u);
      for (T v : adj.get(u)) {
        stack.push(v);
      }
    }
    return reachable;
  }

  public @Nonnull Set<T> visit(@Nonnull T source) {
    final Deque<T> stack = new ArrayDeque<>(List.of(source));
    final Set<T> visited = new HashSet<>();
    while (!stack.isEmpty()) {
      final T u = stack.pop();
      visited.add(u);
      stack.addAll(adj.get(u));
    }
    return visited;
  }

  public @Nonnull Map<T, Integer> getVisitedCount(@Nonnull T source) {
    final Deque<T> stack = new ArrayDeque<>(List.of(source));
    final Map<T, Integer> visited = new HashMap<>();
    while (!stack.isEmpty()) {
      final T u = stack.pop();
      visited.merge(u, 1, Integer::sum);
      stack.addAll(adj.get(u));
    }
    return visited;
  }

  /**
   * Returns all paths from {@code source} to the first reachable node matching {@code
   * targetPredicate}.
   */
  private @Nonnull Set<List<T>> doGetPaths(
      @Nonnull T source, @Nonnull Predicate<T> targetPredicate) {
    final Deque<T> stack = new ArrayDeque<>(List.of(source));
    final Set<List<T>> matches = new HashSet<>();
    List<T> path = new ArrayList<>();
    while (!stack.isEmpty()) {
      final T u = stack.pop();
      path.add(u);
      if (targetPredicate.test(u)) {
        matches.add(path);
        path = new ArrayList<>(List.copyOf(path));
        path.removeLast();
      } else {
        if (adj.get(u).isEmpty()) {
          path.removeLast();
        } else {
          for (T v : adj.get(u)) {
            stack.push(v);
          }
        }
      }
    }
    return matches;
  }
}
