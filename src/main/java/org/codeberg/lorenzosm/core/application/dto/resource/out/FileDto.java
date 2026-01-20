/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.core.application.dto.resource.out;

import org.codeberg.lorenzosm.common.application.dto.out.ApplicationDto;

public record FileDto(String name, byte[] data, Integer size, String mediaType) implements
    ApplicationDto  {}
