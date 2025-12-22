/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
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

  public static @Nonnull ResourceException ofCannotAddChildResourceToItself(){
    return new ResourceException(ResourceError.CANNOT_ADD_CHILD_RESOURCE_TO_ITSELF);
  }

  public static @Nonnull ResourceException ofCannotHaveMultipleParents(){
    return new ResourceException(ResourceError.RESOURCE_CANNOT_HAVE_MULTIPLE_PARENTS);
  }

  public static @Nonnull ResourceException ofCannotRemoveResourceFromItself(){
    return new ResourceException(ResourceError.CANNOT_REMOVE_RESOURCE_FROM_ITSELF);
  }

  public enum ResourceError implements DomainError{
    CANNOT_ADD_CHILD_RESOURCE_TO_ITSELF("resource.cannot_add_child_to_itself"),

    // FIXME: this could be mapped to a 409 (instead of a 403)
    RESOURCE_CANNOT_HAVE_MULTIPLE_PARENTS("resource.cannot_have_multiple_parents"),

    CANNOT_REMOVE_RESOURCE_FROM_ITSELF("resource.cannot_remove_child_from_itself");

    private final String errorId;

    ResourceError(@Nonnull String errorId) {this.errorId = errorId;}

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
