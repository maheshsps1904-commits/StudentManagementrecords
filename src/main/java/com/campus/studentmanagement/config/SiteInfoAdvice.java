package com.campus.studentmanagement.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Makes the college details available to every template as ${site}. */
@ControllerAdvice
public class SiteInfoAdvice {

    private final SiteProperties site;

    public SiteInfoAdvice(SiteProperties site) {
        this.site = site;
    }

    @ModelAttribute("site")
    public SiteProperties site() {
        return site;
    }
}
