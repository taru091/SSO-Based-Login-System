package com.bhel.project.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

/**
 * Request body used when the frontend submits session activity during logout.
 */
public class SessionLogRequest {

    @NotBlank
    private String username;

    private String email;

    @NotBlank
    private String loginTime;

    @NotBlank
    private String logoutTime;

    @NotBlank
    private String duration;

    private List<String> pagesVisited = new ArrayList<>();

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(String loginTime) {
        this.loginTime = loginTime;
    }

    public String getLogoutTime() {
        return logoutTime;
    }

    public void setLogoutTime(String logoutTime) {
        this.logoutTime = logoutTime;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public List<String> getPagesVisited() {
        return pagesVisited;
    }

    public void setPagesVisited(List<String> pagesVisited) {
        this.pagesVisited = pagesVisited;
    }
}
