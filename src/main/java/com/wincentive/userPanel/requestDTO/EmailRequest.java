package com.wincentive.userPanel.requestDTO;

import java.util.List;

public class EmailRequest {
    private List<Mailer> sesMailers;
    private String projectId;

    // Getters and setters
    public List<Mailer> getSesMailers() {
        return sesMailers;
    }

    public void setSesMailers(List<Mailer> sesMailers) {
        this.sesMailers = sesMailers;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
}
