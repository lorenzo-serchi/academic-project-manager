/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.resource.exceptions;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import org.codeberg.lorenzosm.common.domain.model.exceptions.DomainException;
import org.codeberg.lorenzosm.common.domain.model.exceptions.errors.DomainError;

public class ResourceException extends DomainException {

  private ResourceException(@Nonnull ResourceError resourceError, Serializable... args) {
    super(resourceError, args);
  }

  public static @Nonnull ResourceException ofCannotAddChildResourceToItself() {
    return new ResourceException(ResourceError.CANNOT_ADD_CHILD_RESOURCE_TO_ITSELF);
  }

  public static @Nonnull ResourceException ofCannotHaveMultipleParents() {
    return new ResourceException(ResourceError.RESOURCE_CANNOT_HAVE_MULTIPLE_PARENTS);
  }

  public static @Nonnull ResourceException ofCannotRemoveResourceFromItself() {
    return new ResourceException(ResourceError.PARENT_RESOURCE_ASSIGNMENT_DIFFERS);
  }

  public static @Nonnull ResourceException ofParentResourceAssignmentDiffers() {
    return new ResourceException(ResourceError.PARENT_RESOURCE_ASSIGNMENT_DIFFERS);
  }

  public static @Nonnull ResourceException ofFolderCannotHaveData() {
    return new ResourceException(ResourceError.FOLDER_CANNOT_HAVE_DATA);
  }

  public static @Nonnull ResourceException ofInvalidResourceName(
      @Nonnull String name, @Nonnull String invalidSequence) {
    return new ResourceException(ResourceError.INVALID_RESOURCE_NAME, name, invalidSequence);
  }

  public static @Nonnull ResourceException ofInvalidResourcePath(){
    return new ResourceException(ResourceError.INVALID_RESOURCE_PATH);
  }

  public static @Nonnull ResourceException ofOnlyAFolderCanHaveChildren() {
    return new ResourceException(ResourceError.ONLY_A_FOLDER_CAN_HAVE_CHILDREN);
  }

  public static @Nonnull ResourceException ofCreatorMustBeAssignedCandidate() {
    return new ResourceException(ResourceError.CREATOR_MUST_BE_ASSIGNED_CANDIDATE);
  }

  public enum ResourceError implements DomainError {
    CANNOT_ADD_CHILD_RESOURCE_TO_ITSELF("resource.cannot_add_child_to_itself"),

    // FIXME: this could be mapped to a 409 (instead of a 403)
    RESOURCE_CANNOT_HAVE_MULTIPLE_PARENTS("resource.cannot_have_multiple_parents"),

    CANNOT_REMOVE_RESOURCE_FROM_ITSELF("resource.cannot_remove_child_from_itself"),

    PARENT_RESOURCE_ASSIGNMENT_DIFFERS("resource.parent_resource_assignment_differs"),

    FOLDER_CANNOT_HAVE_DATA("resource.folder_cannot_have_data"),

    INVALID_RESOURCE_NAME("resource.resource_name.invalid"),

    INVALID_RESOURCE_PATH("resource.resource_path.invalid"),

    ONLY_A_FOLDER_CAN_HAVE_CHILDREN("resource.only_a_folder_can_have_children"),

    CREATOR_MUST_BE_ASSIGNED_CANDIDATE("resource.creator_must_be_assigned_candidate");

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
