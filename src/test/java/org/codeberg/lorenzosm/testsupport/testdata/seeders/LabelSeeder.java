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
import java.util.List;
import java.util.Set;
import net.datafaker.Faker;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelRepository;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelException;
import org.codeberg.lorenzosm.core.domain.model.label.exceptions.LabelException.LabelError;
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
      final int count = FakerFactory.fromInstancio().number().numberBetween(0, labelCount);
      final Set<Label> spaceLabels = LabelGenerator.generateLabels(space, LABEL_MODEL, count);

      // associate labels in random hierarchies
      for (Label spaceLabel : spaceLabels) {
        final List<Label> otherLabels =
            spaceLabels.stream()
                .filter(l -> !l.equals(spaceLabel))
                .filter(l -> !l.hasParent())
                .toList();
        for (Label otherLabel : otherLabels) {
          if (faker.bool().bool()) {
            // attempt to add other label as child, skip if it would cause a cycle
            try {
              spaceLabel.addChild(otherLabel);
            } catch (LabelException e) {
              if (e.domainError() != LabelError.LABEL_HIERARCHY_CYCLE_DETECTED) {
                throw e;
              }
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
