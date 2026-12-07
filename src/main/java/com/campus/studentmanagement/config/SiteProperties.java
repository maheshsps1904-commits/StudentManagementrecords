package com.campus.studentmanagement.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** College details read from application.properties (prefix "college"). */
@Component
@ConfigurationProperties(prefix = "college")
public class SiteProperties {

    private String name = "Your College Name";
    private String tagline = "";
    private String address = "";
    private String phone = "";
    private String email = "";
    private String hours = "";
    private String mapQuery = "";
    private String adminEmail = "";

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getTagline() { return tagline; }
    public void setTagline(String tagline) { this.tagline = tagline; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getHours() { return hours; }
    public void setHours(String hours) { this.hours = hours; }
    public String getAdminEmail() { return adminEmail; }
    public void setAdminEmail(String adminEmail) { this.adminEmail = adminEmail; }
    public String getMapQuery() { return mapQuery; }
    public void setMapQuery(String mapQuery) { this.mapQuery = mapQuery; }
}
