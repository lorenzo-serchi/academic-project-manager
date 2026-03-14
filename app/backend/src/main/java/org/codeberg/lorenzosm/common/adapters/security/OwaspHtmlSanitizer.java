/*
 * SPDX-FileCopyrightText: 2026 Lorenzo Serchi <lorenzo.serchi@tutanota.com>
 * SPDX-License-Identifier: MIT
 */

package org.codeberg.lorenzosm.common.adapters.security;

import jakarta.annotation.Nonnull;
import jakarta.enterprise.context.Dependent;
import org.codeberg.lorenzosm.common.adapters.rest.util.HtmlSanitizer;
import org.owasp.html.HtmlPolicyBuilder;
import org.owasp.html.PolicyFactory;

@Dependent
public class OwaspHtmlSanitizer implements HtmlSanitizer {

  private static final PolicyFactory POLICY = new HtmlPolicyBuilder()
      .allowCommonBlockElements()
      .allowCommonInlineFormattingElements()
      .toFactory();

  @Override
  public @Nonnull String sanitize(@Nonnull String htmlString) {
    return POLICY.sanitize(htmlString);
  }
}
