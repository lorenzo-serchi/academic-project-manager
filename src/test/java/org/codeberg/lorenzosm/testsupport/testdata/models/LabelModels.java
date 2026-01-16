/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.models;

import static org.instancio.Select.field;

import org.codeberg.lorenzosm.core.domain.model.label.Label;
import org.codeberg.lorenzosm.core.domain.model.label.LabelColor;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.codeberg.lorenzosm.testsupport.testdata.generators.LabelGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.label.LabelDescriptionGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.label.LabelIdGenerator;
import org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.label.LabelNameGenerator;
import org.instancio.Instancio;
import org.instancio.Model;

/**
 * Instancio models break encapsulation. As such, calling code should avoid using them directly to
 * instantiate an object. Instaed, a call to the
 */
public final class LabelModels {

  /**
   * <Strong>Warning</Strong> avoid creating an object directly as it will likely break invariants
   * (!).
   *
   * @see LabelGenerator
   */
  public static final Model<Label> LABEL_MODEL =
      Instancio.of(Label.class)
          .supply(field(Label::getLabelId), new LabelIdGenerator())
          .supply(field(Label::getName), new LabelNameGenerator())
          .supply(field(Label::getDescription), new LabelDescriptionGenerator())
          .supply(
              field(Label::getCreatedAt),
              random -> FakerFactory.fromInstancio().timeAndDate().past())
          .supply(
              field(Label::getColor),
              random ->
                  LabelColor.ofArgb(
                      String.format(
                          "#%02X%02X%02X%02X",
                          random.intRange(0, 255),
                          random.intRange(0, 255),
                          random.intRange(0, 255),
                          random.intRange(0, 255))))
          .lenient() // FIXME: why does Instancio throw an error otherwise?
          .toModel();

  private LabelModels() {}
}
