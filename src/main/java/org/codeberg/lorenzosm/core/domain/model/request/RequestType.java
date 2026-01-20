/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.domain.model.request;

// FIXME: [Clean Architecture] Domain depends on Application (!)

import jakarta.persistence.Tuple;
import org.codeberg.lorenzosm.core.adapters.persistence.request.projectors.RequestProjector;

/**
 * This is a temporary hack until another solution is found (it is redundant as requests form a
 * hierarchy). As of now it is needed in order to allow the outer layers to exhaustively switch
 * (sealed classes don't work well with JPA due to proxying, so switch-casing with instanceof
 * risks missing types of requests).
 *
 * @see RequestProjector#fromTuple(Tuple)
 */
public enum RequestType {
  ASSIGNMENT_PROGRESS_REVIEW,
  TEAM_JOIN,
  TASK_ASSIGNMENT,
  TEAM_VERIFICATION,
}
