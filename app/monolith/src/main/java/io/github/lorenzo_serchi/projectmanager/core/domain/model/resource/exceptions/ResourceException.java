/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.Resource;
import io.github.lorenzo_serchi.projectmanager.core.domain.model.resource.ResourceIdExt;

public class ResourceException extends DomainException {

  private ResourceException(@Nonnull ResourceError resourceError, Serializable... args) {
    super(resourceError, args);
  }

  public static @Nonnull ResourceException ofNotFound(@Nonnull ResourceIdExt resourceId) {
    return new ResourceException(ResourceError.NOT_FOUND, resourceId.toString());
  }

  public static @Nonnull ResourceException ofNotFound(@Nonnull String resourceIdString) {
    return new ResourceException(ResourceError.NOT_FOUND, resourceIdString);
  }

  public static @Nonnull ResourceException ofResourceWithNameAlreadyExists() {
    return new ResourceException(ResourceError.EXISTS_WITH_NAME);
  }

  public static @Nonnull ResourceException ofAlreadyLive() {
    return new ResourceException(ResourceError.ALREADY_LIVE);
  }

  public static @Nonnull ResourceException ofAlreadyArchived() {
    return new ResourceException(ResourceError.ALREADY_ARCHIVED);
  }

  public static @Nonnull ResourceException ofAlreadyDeleted() {
    return new ResourceException(ResourceError.ALREADY_DELETED);
  }

  public static @Nonnull ResourceException ofNotCreatableInArchivedAssignment() {
    return new ResourceException(ResourceError.NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT);
  }

  public static @Nonnull ResourceException ofChildrenLimitReached(int maxChildren) {
    return new ResourceException(ResourceError.CHILDREN_LIMIT_REACHED, maxChildren);
  }

  public static @Nonnull ResourceException ofDepthLimitReached(int maxDepth) {
    return new ResourceException(ResourceError.DEPTH_LIMIT_REACHED, maxDepth);
  }

  public static @Nonnull ResourceException ofNotCreatableInTargetFolder(@Nonnull Resource folder) {
    return new ResourceException(
        ResourceError.NOT_CREATABLE_IN_TARGET_FOLDER, folder.getName().getText());
  }

  public static @Nonnull ResourceException ofCannotCreateNewRoot() {
    return new ResourceException(ResourceError.FOREST_NOT_SUPPORTED);
  }

  public static @Nonnull ResourceException ofParentHasDifferentAssignment() {
    return new ResourceException(ResourceError.PARENT_HAS_DIFFERENT_ASSIGNMENT);
  }

  public static @Nonnull ResourceException ofRootCannotHaveParent() {
    return new ResourceException(ResourceError.ROOT_CANNOT_HAVE_PARENT);
  }

  public static @Nonnull ResourceException ofOnlyRootCannotHaveParent() {
    return new ResourceException(ResourceError.ONLY_ROOT_CANNOT_HAVE_PARENT);
  }

  public static @Nonnull ResourceException ofFileMustHaveData() {
    return new ResourceException(ResourceError.FILES_MUST_HAVE_DATA);
  }

  public static @Nonnull ResourceException ofFolderCannotHaveData() {
    return new ResourceException(ResourceError.FOLDERS_CANNOT_HAVE_DATA);
  }

  public static @Nonnull ResourceException ofInvalidResourceName(
      @Nonnull String name, char invalidChar) {
    return new ResourceException(ResourceError.INVALID_RESOURCE_NAME, name, invalidChar);
  }

  public static @Nonnull ResourceException ofOnlyRootCanHaveBlankName() {
    return new ResourceException(ResourceError.BLANK_NAME_ONLY_ROOT);
  }

  public static @Nonnull ResourceException ofOnlyFoldersCanHaveChildren() {
    return new ResourceException(ResourceError.CHILDREN_ONLY_FOR_FOLDERS);
  }

  public static @Nonnull ResourceException ofCreatableOnlyByParticipants() {
    return new ResourceException(ResourceError.CREATOR_ONLY_PARTICIPANT);
  }

  public static @Nonnull ResourceException ofNotMovableToTargetFolder() {
    return new ResourceException(ResourceError.NOT_MOVABLE_TO_FOLDER);
  }

  public static @Nonnull ResourceException ofNonUserCreatedFolderNotArchivable() {
    return new ResourceException(ResourceError.NON_USER_CREATED_FOLDER_NOT_ARCHIVABLE);
  }

  public static @Nonnull ResourceException ofNonUserCreatedFolderNotDeletable() {
    return new ResourceException(ResourceError.NON_USER_CREATED_FOLDER_NOT_DELETABLE);
  }

  public static @Nonnull ResourceException ofNonUserCreatedFolderNotMovable() {
    return new ResourceException(ResourceError.NON_USER_CREATED_FOLDER_NOT_MOVABLE);
  }

  public static @Nonnull ResourceException ofNonUserCreatedFolderNotRenameable() {
    return new ResourceException(ResourceError.NON_USER_CREATED_FOLDER_NOT_RENAMEABLE);
  }

  public static @Nonnull ResourceException ofLabelAndResourceHaveDifferentSpace() {
    return new ResourceException(ResourceError.LABEL_AND_RESOURCE_HAVE_DIFFERENT_SPACE);
  }

  public static @Nonnull ResourceException ofLabelAlreadyAssigned() {
    return new ResourceException(ResourceError.LABEL_ALREADY_ASSIGNED);
  }

  public static @Nonnull ResourceException ofFoldersCannotHaveLabels() {
    return new ResourceException(ResourceError.FOLDERS_CANNOT_HAVE_LABELS);
  }

  public static @Nonnull ResourceException ofCannotChangeLabelsOnDeletedResource() {
    return new ResourceException(ResourceError.DELETED_LABELS_UNCHANGEABLE);
  }

  public static @Nonnull ResourceException ofLabelsLimitReached(int labelsLimit) {
    return new ResourceException(ResourceError.LABELS_LIMIT_REACHED, labelsLimit);
  }

  public static @Nonnull ResourceException ofCommentsLimitReached(int commentsLimit) {
    return new ResourceException(ResourceError.COMMENTS_LIMIT_REACHED, commentsLimit);
  }

  /** Errors that may occur in the context of a resource. */
  public enum ResourceError implements DomainError {
    /** The Resource could not be found. */
    NOT_FOUND("resource.not_found"),

    /** A resource with the provided name already exists in the parent folder. */
    EXISTS_WITH_NAME("resource.exists_with_name"),

    /** Resource is already live (i.e., not archived, deleted, etc...). */
    ALREADY_LIVE("resource.already_live"),

    /** Resource has already been moved to the archive. */
    ALREADY_ARCHIVED("resource.already_archived"),

    /** Resource has already been moved to the trash. */
    ALREADY_DELETED("resource.already_deleted"),

    /** Cannot create a resource in an archived assignment. */
    NOT_CREATABLE_IN_ARCHIVED_ASSIGNMENT("resource.not_creatable_in_archived_assignment"),

    /** The maximum number of children for a folder has been reached. */
    CHILDREN_LIMIT_REACHED("resource.children_limit_reached"),

    /** The maximum depth for the resource hierarchy has been reached. */
    DEPTH_LIMIT_REACHED("resource.depth_limit_reached"),

    /** Resource cannot be created in the target folder. */
    NOT_CREATABLE_IN_TARGET_FOLDER("resource.not_creatable_in_target_folder"),

    /** Cannot add a new root to the hierarchy. */
    FOREST_NOT_SUPPORTED("resource.forest_not_supported"),

    /** Resource and its parent do not belong to the same assignment. */
    PARENT_HAS_DIFFERENT_ASSIGNMENT("resource.parent_has_different_assignment"),

    /** Root folder of the hierarchy cannot have a parent. */
    ROOT_CANNOT_HAVE_PARENT("resource.root_cannot_have_parent"),

    /** Only the root folder of the hierarchy cannot have a parent. */
    ONLY_ROOT_CANNOT_HAVE_PARENT("resource.only_root_cannot_have_parent"),

    /** Files must be associated with data. */
    FILES_MUST_HAVE_DATA("resource.files_must_have_data"),

    /** Folders can not be associated with data. */
    FOLDERS_CANNOT_HAVE_DATA("resource.folders_cannot_have_data"),

    /** Name of the resource contains one or more invalid characters. */
    INVALID_RESOURCE_NAME("resource.resource_name.invalid"),

    /** Only the root folder of the hierarchy can have a blank name. */
    BLANK_NAME_ONLY_ROOT("resource.only_root_can_have_blank_name"),

    /** Only folders can have children. */
    CHILDREN_ONLY_FOR_FOLDERS("resource.only_a_folder_can_have_children"),

    /** The creator of the resource must be a participant of the assignment. */
    CREATOR_ONLY_PARTICIPANT("resource.creator_must_be_participant"),

    /** Generic error for a resource not being movable to a target folder. */
    NOT_MOVABLE_TO_FOLDER("resource.not_movable_to_folder"),

    /** A folder not created by a user can not be archived. */
    NON_USER_CREATED_FOLDER_NOT_ARCHIVABLE("resource.non_user_created_folder_not_archivable"),

    /** A folder not created by a user can not be moved to the trash folder. */
    NON_USER_CREATED_FOLDER_NOT_DELETABLE("resource.non_user_created_folder_not_deletable"),

    /** A folder not created by a user can not be moved. */
    NON_USER_CREATED_FOLDER_NOT_MOVABLE("resource.non_user_created_folder_not_movable"),

    /** A folder not created by a user can not be renamed. */
    NON_USER_CREATED_FOLDER_NOT_RENAMEABLE("resource.non_user_created_folder_not_renameable"),

    /** Label and resource can not belong to different spaces. */
    LABEL_AND_RESOURCE_HAVE_DIFFERENT_SPACE("resource.label_and_resource_have_different_space"),

    /** Label has already been assigned to the resource. */
    LABEL_ALREADY_ASSIGNED("resource.label_already_assigned"),

    /** Folders can not have assigned labels. */
    FOLDERS_CANNOT_HAVE_LABELS("resource.folders_cannot_have_labels"),

    /** Assigned labels to deleted resources cannot be changed. */
    DELETED_LABELS_UNCHANGEABLE("resource.cannot_change_labels_on_deleted_resource"),

    /** Maximum number of labels assignable to the resource has been reached. */
    LABELS_LIMIT_REACHED("task.labels_limit_reached"),

    /** Maximum number of comments addable to the resource has been reached. */
    COMMENTS_LIMIT_REACHED("task.comments_limit_reached");

    private final String errorId;

    ResourceError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
