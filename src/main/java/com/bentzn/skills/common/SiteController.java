package com.bentzn.skills.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * GET /api/site - the name of the site, skills.site.name, and the line at the top of its pages, skills.site.banner.
 *
 * Author Claude/bentzn
 * Copyright 2026 bentzn
 * SPDX-License-Identifier: Apache-2.0
 */
@RestController
public final class SiteController {

    private final SiteInfo info;


    /**
     * @param nameProp the site's name
     * @param bannerProp the line at the top of every page; empty for none
     */
    public SiteController(@Value("${skills.site.name:Skills}") String nameProp,
            @Value("${skills.site.banner:}") String bannerProp) {
        this.info = new SiteInfo(nameProp, bannerProp == null || bannerProp.isBlank() ? null : bannerProp);
    }


    @GetMapping("/api/site")
    public SiteInfo get() {
        return info;
    }
}
