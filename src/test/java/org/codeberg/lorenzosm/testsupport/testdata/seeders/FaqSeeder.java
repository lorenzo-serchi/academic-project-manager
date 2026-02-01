/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.seeders;

import static org.codeberg.lorenzosm.testsupport.testdata.models.FaqModels.FAQ_MODEL;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import net.datafaker.Faker;
import org.codeberg.lorenzosm.common.adapters.persistence.JpaRepositoryConfig;
import org.codeberg.lorenzosm.core.domain.model.faq.Faq;
import org.codeberg.lorenzosm.core.domain.model.faq.FaqRepository;
import org.codeberg.lorenzosm.core.domain.model.faq.exceptions.FaqException;
import org.codeberg.lorenzosm.core.domain.model.faq.exceptions.FaqException.FaqError;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.codeberg.lorenzosm.testsupport.factories.RepositoryFactory;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.FaqGenerator;

@Dependent
public class FaqSeeder {

  private static final int DEFAULT_FAQ_COUNT = 10;
  private final FaqRepository faqRepository;
  private final int faqCount;

  @Inject
  FaqSeeder(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    this(newBuilder(em, repositoryConfig));
  }

  private FaqSeeder(@Nonnull Builder builder) {
    this.faqRepository = builder.faqRepository;
    this.faqCount = builder.faqCount;
  }

  public static Builder newBuilder(
      @Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
    return new Builder(em, repositoryConfig);
  }

  public @Nonnull Set<Faq> createFaqs(@Nonnull Set<Space> spaces, @Nonnull Set<Label> labels) {
    final Faker faker = FakerFactory.fromInstancio();
    final Set<Faq> faqs = new HashSet<>();
    for (Space space : spaces) {
      // create faqs
      final int count = faker.number().numberBetween(faqCount / 2, faqCount);
      final Set<Faq> spaceFaqs = FaqGenerator.generateFaqs(space, FAQ_MODEL, count);

      // add some labels to each faq
      final Set<Label> spaceLabels =
          labels.stream()
              .filter(label -> label.getSpace().equals(space))
              .collect(Collectors.toSet());
      for (Faq spaceFaq : spaceFaqs) {
        for (Label label : spaceLabels) {
          if (faker.bool().bool()) {
            try {
              spaceFaq.addLabel(label);
            } catch (FaqException e) {
              if (e.domainError() == FaqError.LABEL_LIMIT_REACHED) {
                break;
              } else {
                throw e;
              }
            }
          }
        }
      }
      faqs.addAll(spaceFaqs);
      faqRepository.addAll(spaceFaqs);
    }
    return faqs;
  }

  public static final class Builder {

    private final FaqRepository faqRepository;
    private int faqCount = DEFAULT_FAQ_COUNT;

    public Builder(@Nonnull EntityManager em, @Nonnull JpaRepositoryConfig repositoryConfig) {
      this.faqRepository = RepositoryFactory.faqRepository(em, repositoryConfig);
    }

    public Builder faqCount(int faqCount) {
      this.faqCount = faqCount;
      return this;
    }

    public FaqSeeder build() {
      return new FaqSeeder(this);
    }
  }
}
