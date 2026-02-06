/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.seeders;

import static org.codeberg.lorenzosm.testsupport.testdata.models.LabelModels.LABEL_MODEL;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import net.datafaker.Faker;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelRepository;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelException;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.testsupport.factories.RepositoryFactory;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.LabelGenerator;
import org.instancio.junit.InstancioExtension;

/**
 * Utility class to create labels. Requires a transaction to be active.
 *
 * <p><Strong>Warning:</Strong> The generation is based on the random seed set by Instancio. For
 * reproducibility during JUnit tests it is suggested to use this alongside Instancio's JUnit
 * extension: {@link InstancioExtension}.
 */
@Dependent
public class LabelSeeder {

  private static final int DEFAULT_LABEL_COUNT = 15;
  private final LabelRepository labelRepository;
  private int labelCount;

  @Inject
  LabelSeeder(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    this(newBuilder(em, repositoryConfig));
  }

  private LabelSeeder(Builder builder) {
    labelRepository = builder.labelRepository;
    labelCount = builder.labelCount;
  }

  public static Builder newBuilder(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new Builder(em, repositoryConfig);
  }

  public @Nonnull Set<Label> createLabels(@Nonnull Space space) {
    return createLabels(Set.of(space));
  }

  public @Nonnull Set<Label> createLabels(@Nonnull Set<Space> spaces) {
    final Faker faker = FakerFactory.fromInstancio();
    final Set<Label> labels = new HashSet<>();
    for (Space space : spaces) {
      // create labels
      final int count =
          FakerFactory.fromInstancio().number().numberBetween(labelCount / 2, labelCount);
      final Set<Label> spaceLabels = LabelGenerator.generateLabels(space, LABEL_MODEL, count);

      final Set<Label> rootSpaceLabels =
          spaceLabels.stream().filter(l -> faker.bool().bool()).collect(Collectors.toSet());
      final Set<Label> otherSpaceLabels =
          spaceLabels.stream()
              .filter(l -> !rootSpaceLabels.contains(l))
              .collect(Collectors.toSet());
      for (Label rootSpaceLabel : rootSpaceLabels) {
        for (Label childLabel : otherSpaceLabels) {
          if (faker.bool().bool()) {
            for (Label grandChildLabel : otherSpaceLabels) {
              if (faker.bool().bool()) {
                // attempt to add other label as child, skip if it would cause a cycle
                try {
                  childLabel.addChild(grandChildLabel);
                } catch (LabelException e) {
                  // skip if error occurs
                }
              }
            }
            try {
              rootSpaceLabel.addChild(childLabel);
            } catch (LabelException e) {
              // skip if error occurs
            }
          }
        }
      }
      labelRepository.addAll(spaceLabels);
      labels.addAll(spaceLabels);
    }
    return labels;
  }

  public static final class Builder {

    private final LabelRepository labelRepository;
    private int labelCount = DEFAULT_LABEL_COUNT;

    private Builder(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
      labelRepository = RepositoryFactory.labelRepository(em, repositoryConfig);
    }

    public Builder labelCount(int labelCount) {
      this.labelCount = labelCount;
      return this;
    }

    public LabelSeeder build() {
      return new LabelSeeder(this);
    }
  }
}
