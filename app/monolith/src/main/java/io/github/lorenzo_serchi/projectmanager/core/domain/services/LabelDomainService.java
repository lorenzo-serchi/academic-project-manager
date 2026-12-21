/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.services;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.assertions.DomainAssertion;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.capabilities.DomainCapability;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelColor;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelDescription;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelFactory;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelName;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.LabelRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticRepository;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.spacestatistics.SpaceStatisticType;

@ApplicationScoped
public class LabelDomainService {

  /**
   * <strong>Performance note</strong>: {@code space} is expected to be loaded with its {@link
   * SpaceStatisticType#LABELS LABELS} statistic.
   */
  private static final DomainAssertion<Space> labelCreation =
      (space, runner) ->
          SpaceStatisticType.statisticIncrease.runWith(space, SpaceStatisticType.LABELS, runner);

  private final SpaceStatisticRepository spaceStatisticRepository;
  private final LabelRepository labelRepository;

  @Inject
  public LabelDomainService(
      @Nonnull SpaceStatisticRepository spaceStatisticRepository,
      @Nonnull LabelRepository labelRepository) {
    this.spaceStatisticRepository = spaceStatisticRepository;
    this.labelRepository = labelRepository;
  }

  /**
   * <strong>Performance notes</strong>:
   *
   * <ul>
   *   <li>{@code space} is expected to be loaded with its {@link SpaceStatisticType#LABELS LABELS}
   *       statistic.
   *   <li>{@code parentLabel} is expected to be loaded with its {@code space}.
   * </ul>
   */
  public @Nonnull Label createLabel(
      @Nonnull Space space,
      @Nonnull LabelName name,
      @Nonnull LabelDescription description,
      @Nullable LabelColor color,
      @Nullable Label parentLabel,
      @Nonnull Instant now) {
    labelCreation.assertFor(space);
    final Label label =
        LabelFactory.newLabelBuilder(space, name, description, now)
            .color(color)
            .parentLabel(parentLabel)
            .build();
    labelRepository.add(label);
    spaceStatisticRepository.onLabelEvents(space, label.getDomainEvents());
    return label;
  }

  public void changeLabelName(
      @Nonnull Label label,
      @Nonnull Set<Label> descendants,
      @Nonnull LabelName name,
      @Nonnull Instant now) {
    label.changeName(name, descendants, now);
  }

  public void changeLabelDescription(
      @Nonnull Label label, @Nonnull LabelDescription description, @Nonnull Instant now) {
    label.changeDescription(description, now);
  }

  public void changeLabelColor(
      @Nonnull Label label, @Nonnull LabelColor color, @Nonnull Instant now) {
    label.changeColor(color, now);
  }

  /**
   * <strong>Performance note</strong>: {@code label} is expected to be loaded with its {@code
   * space}.
   */
  public void tombstoneLabel(
      @Nonnull Label label, @Nonnull Set<Label> labelDescendants, @Nonnull Instant now) {
    if (label.tombstone(labelDescendants, now)) {
      spaceStatisticRepository.onLabelEvents(
          label.getSpace(),
          Stream.concat(
                  label.getDomainEvents().stream(),
                  labelDescendants.stream().flatMap(l -> l.getDomainEvents().stream()))
              .collect(Collectors.toSet()));
    }
  }

  /**
   * <strong>Performance note</strong>: {@code space} is expected to be loaded with its {@link
   * SpaceStatisticType#LABELS LABELS} statistic.
   */
  public @Nonnull DomainCapability canCreateLabel(
      @Nonnull Space space, @Nullable Label parentLabel) {
    final DomainCapability canCreateLabel =
        DomainCapability.fromDomainAssertion(labelCreation, space);
    if (parentLabel != null) {
      canCreateLabel.and(parentLabel.canAddChild());
    }
    return canCreateLabel;
  }

  public @Nonnull DomainCapability canChangeName(@Nonnull Label label) {
    return DomainCapability.fromDomainAssertion(Label.nameChange, label);
  }

  public @Nonnull DomainCapability canChangeDescription(@Nonnull Label label) {
    return DomainCapability.fromDomainAssertion(Label.descriptionChange, label);
  }

  public @Nonnull DomainCapability canChangeColor(@Nonnull Label label) {
    return DomainCapability.fromDomainAssertion(Label.colorChange, label);
  }

  public @Nonnull DomainCapability canTombstone(@Nonnull Label label) {
    return DomainCapability.fromDomainAssertion(Label.tombstoning, label);
  }
}
