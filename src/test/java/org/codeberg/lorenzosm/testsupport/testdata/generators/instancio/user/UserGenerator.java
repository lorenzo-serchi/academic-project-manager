/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.testsupport.testdata.generators.instancio.user;


import java.time.Instant;
import java.util.Set;
import net.datafaker.Faker;
import org.codeberg.lorenzosm.core.domain.model.user.Role;
import org.codeberg.lorenzosm.core.domain.model.user.User;
import org.codeberg.lorenzosm.core.domain.model.user.UserId;
import org.codeberg.lorenzosm.core.domain.model.user.UserProfile;
import org.codeberg.lorenzosm.testsupport.testdata.FakerFactory;
import org.instancio.Random;
import org.instancio.generator.AfterGenerate;
import org.instancio.generator.Generator;
import org.instancio.generator.Hints;

public class UserGenerator implements Generator<User> {

  private static final Set<Role> STUDENT_ROLES = Set.of(Role.STUDENT);
  private static final Set<Role> STUDENT_ADMIN_ROLES = Set.of(Role.STUDENT, Role.ADMIN);
  private static final Set<Role> PROFESSOR_ROLES = Set.of(Role.PROFESSOR);
  private static final Set<Role> PROFESSOR_ADMIN_ROLES = Set.of(Role.PROFESSOR, Role.ADMIN);
  private static final Set<Role> ADMIN_ROLES = Set.of(Role.ADMIN);

  @Override
  public User generate(Random random) {
    final Faker faker = FakerFactory.fromInstancio(random);
    final UserId userId = UserId.of(faker.internet().uuid());
    final String firstName = faker.name().firstName();
    final String lastName = faker.name().lastName();
    final String email = faker.internet().emailAddress(firstName + lastName);
    final boolean emailVerified = faker.random().nextBoolean();
    final String username =
        (firstName + "." + lastName).toLowerCase() + faker.number().numberBetween(1, 999);
    final boolean enabled = faker.random().nextBoolean();
    final Set<Role> roles = faker.options().option(
        STUDENT_ROLES,
        STUDENT_ADMIN_ROLES,
        PROFESSOR_ROLES,
        PROFESSOR_ADMIN_ROLES,
        ADMIN_ROLES);
    final Instant createdAt = faker.timeAndDate().past();

    User user = new User(userId, firstName, lastName, email, emailVerified, username, enabled,
        roles, createdAt);

    final UserProfile userProfile = new UserProfileGenerator().generate(random);
    user.changeAbout(userProfile.getAbout());
    user.changeSummary(userProfile.getSummary());
    user.changeProfilePicture(userProfile.getProfilePicture());
    user.changeContactPhone(userProfile.getContactPhone());
    user.changeContactEmail(userProfile.getContactEmail());
    return user;
  }

  @Override
  public Hints hints() {
    return Hints.afterGenerate(AfterGenerate.APPLY_SELECTORS);
  }
}
