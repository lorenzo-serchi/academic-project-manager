/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators;

import static org.codeberg.lorenzosm.testsupport.testdata.InstantUtils.randomAfterOrAt;
import static org.codeberg.lorenzosm.testsupport.testdata.InstantUtils.randomBetween;
import static org.instancio.Select.field;

import jakarta.annotation.Nonnull;
import java.time.Instant;
import java.util.Set;
import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.core.domain.model.space.Space;
import org.instancio.Instancio;
import org.instancio.Model;

public final class AnnouncementGenerator {

  private AnnouncementGenerator() {}

  public static @Nonnull Set<Announcement> generateAnnouncements(
      @Nonnull Space space, @Nonnull Model<Announcement> announcementModel, int announcementCount) {
    final Instant createdAt = randomAfterOrAt(space.getCreatedAt());
    final Instant modifiedAt = randomBetween(createdAt, Instant.now());
    return Instancio.ofSet(announcementModel)
        .size(announcementCount)
        .set(field(Announcement::getSpace), space)
        .set(field(Announcement::getCreatedAt), createdAt)
        .set(field(Announcement::getModifiedAt), modifiedAt)
        .create();
  }
}
