/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resourcecomment;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceName;

public class ResourceCommentException extends DomainException {

  private ResourceCommentException(
      @Nonnull ResourceCommentError resourceCommentError, Serializable... args) {
    super(resourceCommentError, args);
  }

  public static @Nonnull ResourceCommentException ofNotFound(
      @Nonnull ResourceCommentIdExt resourceCommentId) {
    return new ResourceCommentException(
        ResourceCommentError.NOT_FOUND, resourceCommentId.toString());
  }

  public static @Nonnull ResourceCommentException ofNotFound(
      @Nonnull String resourceCommentIdString) {
    return new ResourceCommentException(ResourceCommentError.NOT_FOUND, resourceCommentIdString);
  }

  public static @Nonnull ResourceCommentException ofAlreadyTombstoned() {
    return new ResourceCommentException(ResourceCommentError.ALREADY_TOMBSTONED);
  }

  public static @Nonnull ResourceCommentException ofCreatorMustBeParticipantOfAssignment() {
    return new ResourceCommentException(ResourceCommentError.CREATOR_ONLY_PARTICIPANT);
  }

  public static @Nonnull ResourceCommentException ofFoldersNotCommentable(
      @Nonnull ResourceName folderName) {
    return new ResourceCommentException(
        ResourceCommentError.NOT_CREATABLE_ON_FOLDERS, folderName.getText());
  }

  public static @Nonnull ResourceCommentException ofDeletedResourceNotCommentable() {
    return new ResourceCommentException(ResourceCommentError.NOT_CREATABLE_ON_DELETED_RESOURCE);
  }

  public static @Nonnull ResourceCommentException ofArchivedResourceNotCommentable() {
    return new ResourceCommentException(ResourceCommentError.NOT_CREATABLE_ON_ARCHIVED_RESOURCE);
  }

  public static @Nonnull ResourceCommentException ofNotCreatableInArchivedAssignment() {
    return new ResourceCommentException(ResourceCommentError.NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT);
  }

  public static @Nonnull ResourceCommentException ofNotChangeableOnDeletedResource() {
    return new ResourceCommentException(ResourceCommentError.NOT_CHANGEABLE_ON_DELETED_RESOURCE);
  }

  public static @Nonnull ResourceCommentException ofNotChangeableOnArchivedResource() {
    return new ResourceCommentException(ResourceCommentError.NOT_CHANGEABLE_ON_DELETED_RESOURCE);
  }

  public static @Nonnull ResourceCommentException ofNotTombstoneableOnArchivedResource() {
    return new ResourceCommentException(
        ResourceCommentError.NOT_TOMBSTONEABLE_ON_ARCHIVED_RESOURCE);
  }

  public static @Nonnull ResourceCommentException ofNotChangeableInArchivedAssignment() {
    return new ResourceCommentException(ResourceCommentError.NOT_CHANGEABLE_IN_ARCHIVED_ASSIGNMENT);
  }

  /** Errors that may occur in the context of a resource. */
  public enum ResourceCommentError implements DomainError {
    /** Could not find the resource comment. */
    NOT_FOUND("resource_comment.not_found"),

    /** The resource comment is already tombstoned. */
    ALREADY_TOMBSTONED("resource_comment.already_tombstoned"),

    /** The creator of the comment must be a participant of the assignment. */
    CREATOR_ONLY_PARTICIPANT("resource_comment_creator_must_be_participant"),

    /** Folders are not commentable. */
    NOT_CREATABLE_ON_FOLDERS("resource_comment.not_creatable_on_folders"),

    /** Deleted resources are not commentable. */
    NOT_CREATABLE_ON_DELETED_RESOURCE("resource_comment.not_creatable_on_deleted_resource"),

    /** Archived resources are not commentable. */
    NOT_CREATABLE_ON_ARCHIVED_RESOURCE("resource_comment.not_creatable_on_archived_resource"),

    /** Cannot create a comment on a resource that is in an archived assignment. */
    NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT("resource_comment.not_creatable_in_archived_assignment"),

    /** Comments on deleted resources cannot be changed. */
    NOT_CHANGEABLE_ON_DELETED_RESOURCE("resource_comment.not_changeable_on_deleted_resource"),

    /** Comments on archived resources cannot be changed. */
    NOT_CHANGEABLE_ON_ARCHIVED_RESOURCE("resource_comment.not_changeable_on_archived_resource"),

    /** Comments on archived resources are not tombstoneable. */
    NOT_TOMBSTONEABLE_ON_ARCHIVED_RESOURCE(
        "resource_comment.not_tombstoneable_on_archived_resource"),

    /** Comments in archived assignments cannot be changed. */
    NOT_CHANGEABLE_IN_ARCHIVED_ASSIGNMENT("resource_comment.unchangeable_in_archived_assignment");

    private final String errorId;

    ResourceCommentError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
