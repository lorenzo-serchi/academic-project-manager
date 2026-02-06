/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.user;


import java.net.URI;
import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.user.Email;
import org.codeberg.lorenzosm.core.domain.model.user.Phone;
import org.codeberg.lorenzosm.core.domain.model.user.Picture;
import org.codeberg.lorenzosm.core.domain.model.user.UserProfile;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.Generator;

public class UserProfileGenerator implements Generator<UserProfile> {

  @Override
  public UserProfile generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    final UserProfile userProfile = UserProfile.emptyProfile();
    userProfile.changeSummary(new UserSummaryGenerator().generate(random));
    userProfile.changeAbout(new UserAboutGenerator().generate(random));
    final String roboHashUrl = "https://robohash.org/" + faker.internet().uuid() + ".png";
    userProfile.changeProfilePicture(Picture.of(URI.create(roboHashUrl)));
    userProfile.changeContactPhone(Phone.of(faker.phoneNumber().phoneNumberNational()));
    userProfile.changeContactEmail(Email.of(faker.internet().emailAddress()));
    return userProfile;
  }
}
