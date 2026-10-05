/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.projectmanager.util.testdata.seeders;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.transaction.Transactional.TxType;
import java.util.Set;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.projectmanager.core.domain.model.space.Space;
import org.codeberg.lorenzosm.projectmanager.util.testdata.generators.AnnouncementGenerator;
import org.codeberg.lorenzosm.projectmanager.util.testdata.models.AnnouncementModel;

@ApplicationScoped
@Transactional(TxType.REQUIRES_NEW)
public class AnnouncementSeeder {

  private final AnnouncementGenerator announcementGenerator;

  @Inject
  AnnouncementSeeder(@Nonnull AnnouncementGenerator announcementGenerator) {
    this.announcementGenerator = announcementGenerator;
  }

  public @Nonnull Set<Announcement> createAnnouncements(@Nonnull Space space) {
    return announcementGenerator.generateAnnouncements(space, AnnouncementModel.ofDefault());
  }
}
