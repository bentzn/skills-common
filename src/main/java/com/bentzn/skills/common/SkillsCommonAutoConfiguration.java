package com.bentzn.skills.common;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Import;

/**
 * The library's entry into a site. Spring Boot loads it in every web application that has the library on its
 * classpath, so a site declares the dependency and nothing else. Every bean of the library is registered from here.
 *
 * Author Claude/bentzn
 * Copyright 2026 bentzn
 * SPDX-License-Identifier: Apache-2.0
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@Import({ SiteController.class, CourseStore.class, CourseController.class, PathStore.class, PathController.class,
        AudioController.class, ReviewStore.class, ReviewController.class, GeoIp.class, StatsStore.class,
        StatsController.class })
public class SkillsCommonAutoConfiguration {
}
