/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.models;

import static org.instancio.Select.field;

import org.codeberg.lorenzosm.core.domain.model.announcement.Announcement;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.announcement.AnnouncementIdGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.announcement.AnnouncementMessageGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.announcement.AnnouncementTitleGenerator;
import org.instancio.Instancio;
import org.instancio.Model;

public final class AnnouncementModels {

  public static final Model<Announcement> ANNOUNCEMENT_MODEL =
      Instancio.of(Announcement.class)
          .supply(field(Announcement::getAnnouncementId), new AnnouncementIdGenerator())
          .supply(field(Announcement::getTitle), new AnnouncementTitleGenerator())
          .supply(field(Announcement::getMessage), new AnnouncementMessageGenerator())
          .lenient() // FIXME: why does Instancio throw an error otherwise?
          .toModel();
}
