/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.adapters.persistence.faq;

import static org.assertj.core.api.Assertions.assertThat;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.faqHasLabelInHierarchyOfLabelWithIdIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.faqIdIsIn;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.faqIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.faqIsDrafted;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.faqIsNotDrafted;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.faqIsTombstoned;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.spaceOfFaqIs;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.userIsMemberOfTheSpaceOfTheFaq;
import static io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.FaqSpecification.userIsTheOrganizerOfTheSpaceOfTheFaq;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import io.github.lorenzo_serchi.projectmanager.common.application.util.TransactionUtils;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.EntityLoadStrategy;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.faq.Faq;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.label.Label;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.space.Space;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.user.User;
import io.github.lorenzo_serchi.projectmanager.util.persistence.JpaRepositoryIT;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.FaqModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.SpaceModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.models.UserModel;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.FaqSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.LabelSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceMemberSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.SpaceSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.seeders.UserSeeder;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.FakeInstant;
import io.github.lorenzo_serchi.projectmanager.util.testdata.util.GenerationContext;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class JpaFaqRepositoryIT extends JpaRepositoryIT {

  // TODO [test] write a test for FaqSpecification.ByTextSearch

  @Inject TransactionUtils txUtils;
  @Inject LabelSeeder labelSeeder;
  @Inject FaqSeeder faqSeeder;
  @Inject UserSeeder userSeeder;
  @Inject SpaceSeeder spaceSeeder;
  @Inject SpaceMemberSeeder spaceMemberSeeder;

  // SUT
  @Inject JpaFaqRepository faqRepository;

  @Test
  void finds_all_faqs_with_id_from_a_set() {
    // Given
    // target FAQs
    final Set<Faq> targetFaqs = faqSeeder.createFaqs();

    // non target FAQs
    faqSeeder.createFaqs();

    // When
    final Set<Faq> retrievedFaqs =
        txUtils.runInNewTransaction(() ->
            faqRepository.loadAll(
                faqIdIsIn(targetFaqs.stream().map(Faq::getFaqId).collect(Collectors.toSet()))));

    // Then
    assertThat(retrievedFaqs).containsExactlyInAnyOrderElementsOf(targetFaqs);
  }

  @Test
  void finds_faq_with_a_given_database_id() {
    // Given
    // target FAQ
    final Faq targetFaq = faqSeeder.createFaq();

    // non target FAQs
    faqSeeder.createFaqs();

    // When
    final Optional<Faq> retrievedFaq =
        txUtils.runInNewTransaction(() -> faqRepository.loadBy(faqIs(targetFaq)));

    // Then
    assertThat(retrievedFaq).hasValue(targetFaq);
  }

  @Test
  void finds_all_tombstoned_faqs() {
    // Given
    // tombstoned FAQs
    final Set<Faq> tombstonedFaqs =
        txUtils.runInNewTransaction(() -> {
          final Set<Faq> targetFaqs = faqSeeder.createFaqs();
          for (Faq targetFaq : targetFaqs) {
            targetFaq.tombstone(FakeInstant.NOW);
          }
          return targetFaqs;
        });

    // non target FAQs
    faqSeeder.createFaqs();

    // When
    final Set<Faq> retrievedFaqs =
        txUtils.runInNewTransaction(() ->
            faqRepository.loadAll(faqIsTombstoned(), EntityLoadStrategy.ofIncludingTombstoned()));

    assertThat(retrievedFaqs).containsExactlyInAnyOrderElementsOf(tombstonedFaqs);
  }

  @Test
  void finds_all_drafted_faqs() {
    // Given
    // drafted FAQs
    final Set<Faq> draftedFaqs = faqSeeder.createFaqs(FaqModel.ofDrafted());

    // undrafted FAQs
    faqSeeder.createFaqs(FaqModel.ofUndrafted());

    // When
    final Set<Faq> retrievedFaqs =
        txUtils.runInNewTransaction(() -> faqRepository.loadAll(faqIsDrafted()));

    assertThat(retrievedFaqs).containsExactlyInAnyOrderElementsOf(draftedFaqs);
  }

  @Test
  void finds_all_undrafted_faqs() {
    // Given
    // undrafted FAQs
    final Set<Faq> undraftedFaqs = faqSeeder.createFaqs(FaqModel.ofUndrafted());

    // drafted FAQs
    faqSeeder.createFaqs(FaqModel.ofDrafted());

    // When
    final Set<Faq> retrievedFaqs =
        txUtils.runInNewTransaction(() -> faqRepository.loadAll(faqIsNotDrafted()));

    assertThat(retrievedFaqs).containsExactlyInAnyOrderElementsOf(undraftedFaqs);
  }

  @Disabled("Flaky test: it seems to fail randomly")
  @Test
  void finds_all_faqs_with_labels_or_their_descendants_assigned() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // labels in the space
    final Set<Label> labels = labelSeeder.createLabels(space);

    // labels that should match
    final Set<Label> targetLabels = new HashSet<>();
    labels.forEach(label -> {
      if (targetLabels.stream().anyMatch(label::isDescendantOf)
          || GenerationContext.flipDefaultCoin()) {
        targetLabels.add(label);
      }
    });

    // the root labels of the target label hierarchies
    final Set<Label> targetRootLabels =
        targetLabels.stream()
            .filter(targetLabel -> targetLabel.getParent() == null)
            .collect(Collectors.toSet());

    // FAQs with some of the target labels assigned
    final Set<Faq> targetFaqs = faqSeeder.createFaqs(space, targetLabels);

    // labels that should not match
    final Set<Label> nonTargetLabels =
        labels.stream().filter(label -> !targetLabels.contains(label)).collect(Collectors.toSet());

    // FAQs with some of the non-target labels assigned
    faqSeeder.createFaqs(space, nonTargetLabels);

    // When
    final Set<Faq> retrievedFaqs =
        txUtils.runInNewTransaction(() ->
            faqRepository.loadAll(
                faqHasLabelInHierarchyOfLabelWithIdIn(
                    targetRootLabels.stream().map(Label::getLabelId).collect(Collectors.toSet()))));

    assertThat(retrievedFaqs).containsExactlyInAnyOrderElementsOf(targetFaqs);
  }

  @Test
  void finds_all_faqs_in_a_space() {
    // Given
    // a space
    final Space space = spaceSeeder.createSpace();

    // FAQs in the space
    final Set<Faq> targetFaqs = faqSeeder.createFaqs(space);

    // FAQs not in the space
    faqSeeder.createFaqs();

    // When
    final Set<Faq> retrievedFaqs =
        txUtils.runInNewTransaction(() -> faqRepository.loadAll(spaceOfFaqIs(space)));

    // Then
    assertThat(retrievedFaqs).containsExactlyInAnyOrderElementsOf(targetFaqs);
  }

  @Test
  void finds_all_faqs_in_spaces_where_a_student_is_a_member() {
    // Given
    // a student
    final User student = userSeeder.createUser(UserModel.ofVerifiedStudent());

    // spaces
    final Set<Space> spaces = spaceSeeder.createSpaces(SpaceModel.ofJoinable());

    // FAQs in the spaces
    final Set<Faq> targetFaqs =
        spaces.stream()
            .map(space -> faqSeeder.createFaqs(space))
            .flatMap(Set::stream)
            .collect(Collectors.toSet());

    // the student joins the spaces
    spaceMemberSeeder.createSpaceMembers(spaces, student);

    // other FAQs exist in other spaces
    faqSeeder.createFaqs();

    // When
    final Set<Faq> retrievedFaqs =
        txUtils.runInNewTransaction(
            () -> faqRepository.loadAll(userIsMemberOfTheSpaceOfTheFaq(student.getUserId())));

    // Then
    assertThat(retrievedFaqs).containsExactlyInAnyOrderElementsOf(targetFaqs);
  }

  @Test
  void finds_all_faqs_in_spaces_where_a_professor_it_the_organizer() {
    // Given
    // a professor
    final User professor = userSeeder.createUser(UserModel.ofVerifiedProfessor());

    // spaces
    final Set<Space> spaces = spaceSeeder.createSpaces(professor);

    // FAQs in the spaces
    final Set<Faq> targetFaqs =
        spaces.stream()
            .map(space -> faqSeeder.createFaqs(space))
            .flatMap(Set::stream)
            .collect(Collectors.toSet());

    // other FAQs exist in other spaces
    faqSeeder.createFaqs();

    // When
    final Set<Faq> retrievedFaqs =
        txUtils.runInNewTransaction(() ->
            faqRepository.loadAll(userIsTheOrganizerOfTheSpaceOfTheFaq(professor.getUserId())));

    // Then
    assertThat(retrievedFaqs).containsExactlyInAnyOrderElementsOf(targetFaqs);
  }
}
