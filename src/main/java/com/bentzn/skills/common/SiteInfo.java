package com.bentzn.skills.common;

/**
 * What the pages show of the site.
 *
 * Author Claude/bentzn
 * Copyright 2026 bentzn
 * SPDX-License-Identifier: Apache-2.0
 *
 * @param name the site's name
 * @param banner the line at the top of every page, null when there is none
 */
public record SiteInfo(String name, String banner) {
}
