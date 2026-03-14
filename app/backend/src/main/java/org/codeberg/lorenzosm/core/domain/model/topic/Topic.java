/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.topic;

import static org.codeberg.lorenzosm.core.domain.model.topic.events.TopicEventFactory.messageCreated;

import jakarta.annotation.Nonnull;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKey;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import org.codeberg.lorenzosm.common.domain.model.AggregateRoot;
import org.codeberg.lorenzosm.core.domain.model.assignment.Assignment;
import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.spacemember.SpaceMember;
import org.codeberg.lorenzosm.core.domain.model.topic.events.TopicEvent;
import org.codeberg.lorenzosm.core.domain.model.topic.exceptions.MessageNotFoundException;
import org.codeberg.lorenzosm.core.domain.model.topic.exceptions.TopicException;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"title", "assignment_id"}))
public class Topic extends AggregateRoot<TopicId, TopicEvent> {

  @Embedded
  private @NotNull TopicId topicId;

  @ManyToOne(optional = false, fetch = FetchType.LAZY)
  private @NotNull Assignment assignment;

  @Embedded
  private @NotNull TopicTitle title;

  @Embedded
  private @NotNull TopicBody body;

  @Enumerated(value = EnumType.STRING)
  private @NotNull TopicUrgency urgency;

  private boolean locked;

  // TODO: add a limit on the number of labels
  // FIXME: [performance] unidirectional (separate join table)
  @ManyToMany
  @JoinTable(
      name = "topic_label",
      joinColumns = @JoinColumn(name = "topic_id", nullable = false),
      inverseJoinColumns = @JoinColumn(name = "label_id", nullable = false))
  private @NotNull Set<Label> labels;

  @NotNull
  @PastOrPresent
  private Instant createdAt;

  @NotNull
  @PastOrPresent
  private Instant modifiedAt;

  @ManyToOne(optional = false)
  private @NotNull SpaceMember creator;

  @OneToMany(mappedBy = Message_.TOPIC, cascade = CascadeType.ALL, orphanRemoval = true)
  @MapKey(name = Message_.MESSAGE_ID)
  private @NotNull Map<MessageId, Message> messages;

  // TODO add labels

  protected Topic() {}

  private Topic(@Nonnull Builder builder) {
    topicId = Objects.requireNonNull(builder.topicId);
    assignment = Objects.requireNonNull(builder.assignment);
    title = Objects.requireNonNull(builder.title);
    body = Objects.requireNonNull(builder.body);
    urgency = Objects.requireNonNull(builder.urgency);
    locked = builder.locked;
    labels = new HashSet<>(builder.labels);
    createdAt = Objects.requireNonNull(builder.createdAt);
    modifiedAt = Objects.requireNonNull(builder.modifiedAt);
    creator = Objects.requireNonNull(builder.creator);
    messages = new HashMap<>(builder.messages);
  }

  public static Builder newBuilder(
      @Nonnull TopicId topicId,
      @Nonnull Assignment assignment,
      @Nonnull TopicTitle title,
      @Nonnull TopicBody body,
      @Nonnull SpaceMember creator) {
    return new Builder(topicId, assignment, title, body, creator);
  }

  public void lock() {
    if (!isLocked()) {
      this.locked = true;
    }
  }

  public void unlock() {
    if (isLocked()) {
      this.locked = false;
    }
  }

  public void changeTitle(@Nonnull TopicTitle title) {
    if (!isLocked()) {
      this.title = title;
    }
    throw TopicException.ofCannotChangeTitleOfLockedTopic();
  }

  public void changeBody(@Nonnull TopicBody body) {
    if (!isLocked()) {
      this.body = body;
    }
    throw TopicException.ofCannotChangeBodyOfLockedTopic();
  }

  public void changeMessageText(@Nonnull MessageId messageId, @Nonnull MessageText text) {
    final Message message = messages.get(messageId);
    if (message != null) {
      message.modifyText(text);
    }
    throw new MessageNotFoundException(messageId);
  }

  public void addMessage(@Nonnull MessageText text, @Nonnull SpaceMember creator) {
    final Message message = TopicFactory.initializeMessage(this, text, creator);
    messages.put(message.getMessageId(), message);
    raiseEvent(messageCreated(topicId, message.getText(), message.getCreatorUserId(), null));
  }

  public void replyToMessage(@Nonnull MessageId parentMessageId, @Nonnull Message reply) {
    final Message parentMessage = messages.get(parentMessageId);
    if (parentMessage != null) {
      parentMessage.addReply(reply);
      reply.setTopic(this);
      raiseEvent(
          messageCreated(
              topicId, reply.getText(), reply.getCreatorUserId(), parentMessage.getMessageId()));
    }
    throw new MessageNotFoundException(reply.getMessageId());
  }

  public void clearMessageText(@Nonnull MessageId messageId) {
    final Message message = messages.get(messageId);
    message.clearText();
  }

  // TODO: add timeout
  public void changeUrgency(@Nonnull TopicUrgency urgency) {
    this.urgency = urgency;
  }

  public void addLabels(@Nonnull Set<Label> labels) {
    this.labels.addAll(labels);
  }

  public void addLabel(@Nonnull Label label) {
    labels.add(label);
  }

  public void removeLabel(@Nonnull Label label) {
    labels.remove(label);
  }

  public @Nonnull TopicId getTopicId() {
    return topicId;
  }

  public @Nonnull Assignment getAssignment() {
    return assignment;
  }

  public @Nonnull TopicTitle getTitle() {
    return title;
  }

  public @Nonnull TopicBody getBody() {
    return body;
  }

  public @Nonnull TopicUrgency getUrgency() {
    return urgency;
  }

  public boolean isLocked() {
    return locked;
  }

  public @Nonnull Set<Label> getLabels() {
    return Set.copyOf(labels);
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

  public @Nonnull Set<Message> getMessages() {
    return new HashSet<>(messages.values());
  }

  @Override
  public boolean equals(Object o) {
    if (!(o instanceof Topic topic)) {
      return false;
    }
    if (!super.equals(o)) {
      return false;
    }
    return Objects.equals(topicId, topic.topicId);
  }

  @Override
  public int hashCode() {
    return Objects.hash(super.hashCode(), topicId);
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", Topic.class.getSimpleName() + "[", "]")
        .add("topicId=" + topicId)
        .toString();
  }

  public static final class Builder {

    private final TopicId topicId;
    private final Assignment assignment;
    private final TopicTitle title;
    private final TopicBody body;
    private final Instant createdAt;
    private final Instant modifiedAt;
    private final SpaceMember creator;

    private boolean locked;
    private Set<Label> labels = new HashSet<>();
    private final HashMap<MessageId, Message> messages = new HashMap<>();
    private TopicUrgency urgency = TopicUrgency.LOW;

    private Builder(
        @Nonnull TopicId topicId,
        @Nonnull Assignment assignment,
        @Nonnull TopicTitle title,
        @Nonnull TopicBody body,
        @Nonnull SpaceMember creator) {
      this.topicId = topicId;
      this.assignment = assignment;
      this.title = title;
      this.body = body;
      this.createdAt = Instant.now();
      this.modifiedAt = this.createdAt;
      this.creator = creator;
    }

    public Builder locked(boolean locked) {
      this.locked = locked;
      return this;
    }

    public Builder labels(@Nonnull Set<Label> labels) {
      this.labels = labels;
      return this;
    }

    public Builder urgency(@Nonnull TopicUrgency urgency) {
      this.urgency = urgency;
      return this;
    }

    public Topic build() {
      return new Topic(this);
    }
  }
}
