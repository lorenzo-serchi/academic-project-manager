/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment;

import static org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.events.ResourceCommentEventFactory.commentCreated;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.events.ResourceCommentEventFactory.commentTombstoned;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.Objects;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.DomainAssertion;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.AggregateRoot;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resource.Resource;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.ResourceCommentException.ResourceCommentError;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.resourcecomment.events.ResourceCommentEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt_;

@Entity
public class ResourceComment extends AggregateRoot<ResourceCommentIdExt, ResourceCommentEvent> {

  // Domain Assertions
  public static final DomainAssertion<ResourceComment> textChange =
      (resourceComment, runner) -> {
        // nothing about a comment stops its text from being changed
      };

  public static final DomainAssertion<ResourceComment> tombstoning =
      (resourceComment, runner) -> {
        if (resourceComment.tombstonedAt != null) {
          runner.addException(ResourceCommentException::ofAlreadyTombstoned);
        }
      };

  @Embedded private @NotNull ResourceCommentIdExt commentId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Resource resource;

  // TODO [feature] add replies (max. depth: 1)

  @Embedded private @NotNull ResourceCommentText text;

  private @NotNull @PastOrPresent Instant createdAt;

  private @PastOrPresent Instant modifiedAt;

  private @PastOrPresent Instant tombstonedAt;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull SpaceMember creator;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserIdExt_.ID, column = @Column(name = "creator_user_id_ext"))
  private @NotNull UserIdExt creatorUserId;

  protected ResourceComment() {}

  private ResourceComment(
      @Nonnull ResourceCommentIdExt commentId,
      @Nonnull Resource resource,
      @Nonnull ResourceCommentText text,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    this.commentId = Objects.requireNonNull(commentId);
    this.resource = Objects.requireNonNull(resource);
    this.text = Objects.requireNonNull(text);
    this.createdAt = now;
    this.modifiedAt = null;
    this.tombstonedAt = null;
    this.creator = Objects.requireNonNull(creator);
    this.creatorUserId = Objects.requireNonNull(creator.getUserId());
  }

  public static @Nonnull ResourceComment of(
      @Nonnull ResourceCommentIdExt commentId,
      @Nonnull Resource resource,
      @Nonnull ResourceCommentText text,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    final ResourceComment comment = new ResourceComment(commentId, resource, text, creator, now);
    comment.raiseEvent(commentCreated(comment, comment.getCreatedAt()));
    return comment;
  }

  public void changeText(@Nonnull ResourceCommentText updatedText, @Nonnull Instant now) {
    textChange.assertFor(this);
    if (!text.equals(updatedText)) {
      text = updatedText;
      modifiedAt = now;
    }
  }

  /**
   * @return {@code true} iff the resource comment was tombstoned as a result of this action.
   */
  public boolean tombstone(@Nonnull Instant now) {
    if (tombstoning.isGrantedFor(this, notThrowingOn(ResourceCommentError.ALREADY_TOMBSTONED))) {
      tombstonedAt = now;
      raiseEvent(commentTombstoned(this, tombstonedAt));
      return true;
    }
    return false;
  }

  public @Nonnull ResourceCommentIdExt getCommentId() {
    return commentId;
  }

  public @Nonnull Resource getResource() {
    return resource;
  }

  public @Nonnull ResourceCommentText getText() {
    return text;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nullable Instant getModifiedAt() {
    return modifiedAt;
  }

  public @Nonnull SpaceMember getCreator() {
    return creator;
  }

  public @Nonnull UserIdExt getCreatorUserId() {
    return creatorUserId;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), commentId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof ResourceComment comment)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(commentId, comment.commentId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", ResourceComment.class.getSimpleName() + "[", "]")
        .add("commentId=" + commentId)
        .toString();
  }

  public enum ResourceCommentLoadableField implements EntityLoadableField {
    RESOURCE,
    RESOURCE_ASSIGNMENT,
    CREATOR,
    CREATOR_USER
  }
}
