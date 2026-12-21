/*
 * SPDX-FileCopyrightText: 2025-2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package io.github.lorenzo_serchi.projectmanager.util.persistence.performance;

import com.p6spy.engine.spy.P6DataSource;
import io.hypersistence.utils.logging.InlineQueryLogEntryCreator;
import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.ApplicationScoped;
import javax.sql.DataSource;
import net.ttddyy.dsproxy.listener.ChainListener;
import net.ttddyy.dsproxy.listener.DataSourceQueryCountListener;
import net.ttddyy.dsproxy.listener.logging.SLF4JQueryLoggingListener;
import net.ttddyy.dsproxy.support.ProxyDataSourceBuilder;

@ApplicationScoped
public class DataSourceProxyUtil {

  /**
   * Returns a proxied datasource.
   *
   * <p>see: <a
   * href="https://vladmihalcea.com/how-to-detect-the-n-plus-one-query-problem-during-testing">how
   * to detect N+1 query problem during testing</a>
   */
  public static DataSource getProxiedDataSource(
      @Nonnull DataSource dataSource, @Nonnull ProxyType type) {
    return switch (type) {
      case P6SPY -> getP6SpyDataSource(dataSource);
      case DATASOURCE_PROXY -> getDatasourceProxyDataSource(dataSource);
    };
  }

  private static DataSource getP6SpyDataSource(@Nonnull DataSource originalDataSource) {
    // configured with spy.properties
    return new P6DataSource(originalDataSource);
  }

  private static DataSource getDatasourceProxyDataSource(@Nonnull DataSource originalDataSource) {
    // configure listeners
    final ChainListener listener = new ChainListener();
    final SLF4JQueryLoggingListener loggingListener = new SLF4JQueryLoggingListener();
    loggingListener.setQueryLogEntryCreator(new InlineQueryLogEntryCreator());
    listener.addListener(loggingListener);
    listener.addListener(new DataSourceQueryCountListener());

    // create proxy datasource
    return ProxyDataSourceBuilder.create(originalDataSource)
        .name("ProxyDataSource")
        .multiline()
        .listener(listener)
        .build();
  }

  public enum ProxyType {
    /** see: <a href="https://github.com/p6spy/p6spy">P6Spy GitHub</a> */
    P6SPY,

    /**
     * see: <a href="https://github.com/jdbc-observations/datasource-proxy">datasource-proxy
     * GitHub</a>
     */
    DATASOURCE_PROXY
  }
}
