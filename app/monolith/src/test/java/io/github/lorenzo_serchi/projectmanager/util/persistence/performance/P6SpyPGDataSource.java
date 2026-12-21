/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.persistence.performance;

import com.p6spy.engine.spy.P6DataSource;
import org.postgresql.xa.PGXADataSource;

/**
 * A way to have P6Spy work well enough with Quarkus in order to capture and count statements for
 * N+1 monitoring.
 *
 * <p>credit to <a href="https://github.com/jhalliday/quarkus-p6spy">jhalliday</a>.
 */
public class P6SpyPGDataSource extends P6DataSource {

  private final PGXADataSource nativeDataSource;

  public P6SpyPGDataSource() {
    // ServiceLoader use in Quarkus is a mess, so just hook in a factory here instead.
    setJdbcEventListenerFactory(P6SpyStatementCountListener::new);

    // no config here - it comes later via the setters below
    nativeDataSource = new PGXADataSource();

    // this shortcuts most p6spy initialization:
    realDataSource = nativeDataSource;
  }

  // wires quarkus.datasource.jdbc.url
  // (use the real url, not the spy one)
  public void setUrl(String url) {
    nativeDataSource.setUrl(url);
    nativeDataSource.setPassword("");
  }

  // wires quarkus.datasource.username (not '.user', because reasons.)
  public void setUser(String user) {
    nativeDataSource.setUser(user);
  }

  // wires quarkus.datasource.password
  public void setPassword(String password) {
    nativeDataSource.setPassword(password);
  }
}
