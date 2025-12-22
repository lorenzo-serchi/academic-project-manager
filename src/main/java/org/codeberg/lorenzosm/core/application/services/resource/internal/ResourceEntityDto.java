/*
 * SPDX-FileCopyrightText: 2025 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.services.resource.internal;

import java.time.Instant;
import org.codeberg.lorenzosm.common.application.EntityDto;
import org.codeberg.lorenzosm.core.application.services.spacemember.internal.SpaceMemberEntityDto;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceId;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourceName;
import org.codeberg.lorenzosm.core.domain.model.resource.ResourcePath;
import org.codeberg.lorenzosm.core.domain.model.task.TaskId;

public record ResourceEntityDto(
    Long id,
    ResourceId resourceId,
    TaskId taskId,
    boolean folder,
    ResourceName name,
    ResourcePath path,
    String mediaType,
    Integer size,
    //    Set<LabelEntityDto> labels, // TODO: [implement]
    SpaceMemberEntityDto creator,
    Instant createdAt)
    implements EntityDto {}
