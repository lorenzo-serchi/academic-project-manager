/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.core.domain.model.project;

import jakarta.annotation.Nonnull;
import java.io.Serializable;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainError;
import io.github.lorenzo_serchi.projectmanager.common.domain.model.exceptions.DomainException;

public class ProjectException extends DomainException {

  private ProjectException(@Nonnull ProjectError projectError, Serializable... args) {
    super(projectError, args);
  }

  public static @Nonnull ProjectException ofProjectWithNameAlreadyExists() {
    return new ProjectException(ProjectError.EXISTS_WITH_NAME);
  }

  /** Errors that may occur in the context of a project. */
  public enum ProjectError implements DomainError {

    /** A name with the provided name already exists in the user's created projects. */
    EXISTS_WITH_NAME("project.exists_with_name");

    private final String errorId;

    ProjectError(@Nonnull String errorId) {
      this.errorId = errorId;
    }

    @Override
    public @Nonnull String errorId() {
      return errorId;
    }
  }
}
