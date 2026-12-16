/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.common.application.util.TransactionUtils;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.assignment.AssignmentRepository;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceComment;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.util.testdata.generators.ResourceCommentGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.ResourceCommentModel;

@ApplicationScoped
@Transactional
public class ResourceCommentSeeder {

  private final TransactionUtils txUtils;
  private final AssignmentRepository assignmentRepository;
  private final ResourceCommentGenerator resourceCommentGenerator;

  @Inject
  public ResourceCommentSeeder(
      @Nonnull TransactionUtils txUtils,
      @Nonnull AssignmentRepository assignmentRepository,
      @Nonnull ResourceCommentGenerator resourceCommentGenerator) {
    this.txUtils = txUtils;
    this.assignmentRepository = assignmentRepository;
    this.resourceCommentGenerator = resourceCommentGenerator;
  }

  public @Nonnull ResourceComment createResourceComment(
      @Nonnull Resource resource, @Nonnull SpaceMember creator) {
    return resourceCommentGenerator.generateResourceComment(
        resource, Set.of(creator), ResourceCommentModel.ofDefault());
  }

  public @Nonnull ResourceComment createResourceComment(@Nonnull Resource resource) {
    final Set<SpaceMember> assignmentParticipants =
        txUtils.runInNewTransaction(() ->
            assignmentRepository
                .loadById(resource.getAssignment().getAssignmentId())
                .orElseThrow()
                .getParticipants());
    return resourceCommentGenerator.generateResourceComment(
        resource, assignmentParticipants, ResourceCommentModel.ofDefault());
  }

  public @Nonnull Set<ResourceComment> createResourceComments(
      @Nonnull Resource resource, int count) {
    return resourceCommentGenerator.generateResourceComments(
        resource, ResourceCommentModel.ofDefault(), count);
  }
}
