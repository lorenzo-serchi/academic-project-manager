/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.topic;

import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.common.domain.model.AbstractBaseEntity;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.topic.exceptions.MessageExistsException;
import org.codeberg.lorenzosm.core.domain.model.topic.exceptions.MessageNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.topic.exceptions.TopicException;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserId_;

@Entity
public class Message extends AbstractBaseEntity {

  @Embedded
  private @NotNull MessageId messageId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Topic topic;

  @Embedded
  private MessageText text;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  @NotNull
  @PastOrPresent
  private Instant modifiedAt;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull SpaceMember creator;

  /* Duplicated here in order to reduce cartesian explosion when user identifier is required. */
  @Embedded
  @AttributeOverride(name = UserId_.ID, column = @Column(name = "user_id_ext"))
  private @NotNull UserId creatorUserId;

  @ManyToOne(fetch = FetchType.LAZY)
  private Message parentMessage;

  @OneToMany(mappedBy = Message_.PARENT_MESSAGE, cascade = CascadeType.ALL, orphanRemoval = true)
  private @NotNull List<Message> replies;

  protected Message() {}

  public Message(
      @Nonnull MessageId messageId,
      @Nonnull Topic topic,
      @Nonnull MessageText text,
      @Nonnull SpaceMember creator) {
    this.messageId = Objects.requireNonNull(messageId);
    this.topic = Objects.requireNonNull(topic);
    this.text = Objects.requireNonNull(text);
    this.createdAt = Instant.now();
    this.modifiedAt = Objects.requireNonNull(createdAt);
    this.creator = Objects.requireNonNull(creator);
    this.creatorUserId = Objects.requireNonNull(creator.getUserId());
    this.parentMessage = null;
    this.replies = new ArrayList<>();
  }

  public void modifyText(@Nullable MessageText text) {
    this.text = text;
    this.modifiedAt = Instant.now();
  }

  public void clearText() {
    this.text = null;
    this.modifiedAt = Instant.now();
  }

  public void addReply(@Nonnull Message message) {
    if (this.equals(message)) {
      throw TopicException.ofMessageCannotReplyToItself();
    }
    if (message.parentMessage != null) {
      throw TopicException.ofMessageCannotHaveMultipleParents();
    }
    if (replies.contains(message)) {
      throw MessageExistsException.ofGeneric();
    }
    message.parentMessage = this;
    replies.add(message);
  }

  public void removeReply(@Nonnull Message message) {
    if (this.equals(message)) {
      throw TopicException.ofCannotRemoveMessageFromItself();
    }
    if (!replies.contains(message)) {
      throw new MessageNotFoundException();
    }
    message.parentMessage = null;
    replies.remove(message);
  }

  public boolean isReply() {
    return parentMessage != null;
  }

  public @Nonnull MessageId getMessageId() {
    return messageId;
  }

  public @Nonnull Topic getTopic() {
    return topic;
  }

  void setTopic(@Nonnull Topic topic) {
    this.topic = topic;
  }

  public @Nonnull MessageText getText() {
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

  public @Nonnull UserId getCreatorUserId() {
    return creatorUserId;
  }

  public @Nullable Message getParentMessage() {
    return parentMessage;
  }

  public @Nonnull Set<Message> getReplies() {
    return Set.copyOf(replies);
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Message message)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(messageId, message.messageId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), messageId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Message.class.getSimpleName() + "[", "]")
        .add("messageId=" + messageId)
        .toString();
  }
}
