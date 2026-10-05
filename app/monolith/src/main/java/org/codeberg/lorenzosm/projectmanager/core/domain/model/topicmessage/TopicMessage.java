/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage;

import static java.util.Collections.emptySet;
import static org.codeberg.lorenzosm.projectmanager.common.domain.model.assertions.AssertionRunnerOptions.notThrowingOn;
import static org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.events.TopicMessageEventFactory.messageCreated;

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
import org.codeberg.lorenzosm.projectmanager.common.domain.model.entity.tree.AbstractTreeNode;
import org.codeberg.lorenzosm.projectmanager.common.domain.model.repository.EntityLoadableField;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topic.Topic;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.TopicMessageException.TopicMessageError;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.topicmessage.events.TopicMessageEvent;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.user.UserIdExt_;

@Entity
public class TopicMessage
    extends AbstractTreeNode<TopicMessage, TopicMessageIdExt, TopicMessageEvent> {

  public static final int MAX_REPLIES = 50;
  public static final int MAX_DEPTH = 10;

  // Domain Assertions
  public static final DomainAssertion<TopicMessage> textChange =
      (topicMessage, runner) -> {
        // FIXME [deletion] what about tombstoned status (other text fields in other entities too)
        // nothing about a message stops its text from being changed
      };

  private static final DomainAssertion<TopicMessage> tombstoning =
      (topicMessage, runner) -> {
        if (topicMessage.tombstonedAt != null) {
          runner.addException(TopicMessageException::ofAlreadyTombstoned);
        }
      };

  @Embedded private @NotNull TopicMessageIdExt messageId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Topic topic;

  @Embedded private @NotNull TopicMessageText text;

  private @NotNull @PastOrPresent Instant createdAt;

  private @PastOrPresent Instant modifiedAt;

  private @PastOrPresent Instant tombstonedAt;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull SpaceMember creator;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserIdExt_.ID, column = @Column(name = "creator_user_id_ext"))
  private @NotNull UserIdExt creatorUserId;

  @ManyToOne(fetch = FetchType.LAZY)
  private TopicMessage parentMessage;

  protected TopicMessage() {}

  private TopicMessage(
      @Nonnull TopicMessageIdExt messageId,
      @Nonnull Topic topic,
      @Nonnull TopicMessageText text,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    super(messageId.toString());
    this.messageId = Objects.requireNonNull(messageId);
    this.topic = Objects.requireNonNull(topic);
    this.text = Objects.requireNonNull(text);
    this.createdAt = now;
    this.modifiedAt = null;
    this.tombstonedAt = null;
    this.creator = Objects.requireNonNull(creator);
    this.creatorUserId = creator.getUserId();
  }

  public static @Nonnull TopicMessage of(
      @Nonnull TopicMessageIdExt messageId,
      @Nonnull Topic topic,
      @Nullable TopicMessage parentMessage,
      @Nonnull TopicMessageText text,
      @Nonnull SpaceMember creator,
      @Nonnull Instant now) {
    final TopicMessage message = new TopicMessage(messageId, topic, text, creator, now);
    AbstractTreeNode.moveTreeNode(message, parentMessage, null, emptySet(), emptySet());
    message.raiseEvent(messageCreated(message, now));
    return message;
  }

  public void changeText(@Nonnull TopicMessageText updatedText, @Nonnull Instant now) {
    textChange.assertFor(this);
    if (!text.equals(updatedText)) {
      text = updatedText;
      modifiedAt = now;
    }
  }

  /**
   * @return {@code true} iff the task was tombstoned as a result of this action.
   */
  public boolean tombstone(@Nonnull Instant now) {
    if (tombstoning.isGrantedFor(this, notThrowingOn(TopicMessageError.ALREADY_TOMBSTONED))) {
      tombstonedAt = now;
      return true;
    }
    return false;
  }

  @Override
  protected void syncWithParent(@Nonnull TopicMessage parent) {
    tombstonedAt = parent.tombstonedAt;
  }

  @Override
  protected @Nonnull DomainAssertion<TopicMessage> getChildrenAdditionAssertionInternal() {
    return (topicMessage, runner) -> {
      // FIXME [deletion] what about tombstoned messages
      // nothing about a topic message stops children from being added
    };
  }

  @Override
  protected int getMaxChildren() {
    return MAX_REPLIES;
  }

  @Override
  protected int getMaxDepth() {
    return MAX_DEPTH;
  }

  @Override
  protected @Nullable TopicMessage getParent() {
    return parentMessage;
  }

  @Override
  protected void setParent(@Nullable TopicMessage parent) {
    if (parent != null && !parent.getTopic().equals(topic)) {
      throw TopicMessageException.ofParentHasDifferentTopic();
    }
    this.parentMessage = parent;
  }

  @Override
  protected @Nonnull TopicMessageException onMaxDepthReached(int maxDepth) {
    return TopicMessageException.ofDepthLimitReached(maxDepth);
  }

  @Override
  protected @Nonnull TopicMessageException onMaxChildrenReached(int maxReplies) {
    return TopicMessageException.ofRepliesLimitReached(maxReplies);
  }

  public @Nonnull TopicMessageIdExt getMessageId() {
    return messageId;
  }

  public @Nonnull Topic getTopic() {
    return topic;
  }

  public @Nonnull TopicMessageText getText() {
    return text;
  }

  public @Nonnull Instant getCreatedAt() {
    return createdAt;
  }

  public @Nonnull Instant getModifiedAt() {
    return modifiedAt;
  }

  public @Nonnull SpaceMember getCreator() {
    return creator;
  }

  public @Nonnull UserIdExt getCreatorUserId() {
    return creatorUserId;
  }

  public @Nullable TopicMessage getParentMessage() {
    return parentMessage;
  }

  /** <strong>Performance note</strong>: {@code parentMessage} is expected to be loaded. */
  public @Nullable TopicMessageIdExt getParentMessageId() {
    return parentMessage != null ? parentMessage.messageId : null;
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), messageId);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof TopicMessage topicMessage)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(messageId, topicMessage.messageId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", TopicMessage.class.getSimpleName() + "[", "]")
        .add("messageId=" + messageId)
        .toString();
  }

  public enum TopicMessageLoadableField implements EntityLoadableField {
    CREATOR,
    CREATOR_USER,
    PARENT,
    TOPIC,
    TOPIC_ASSIGNMENT,
    TOPIC_ASSIGNMENT_SPACE
  }
}
