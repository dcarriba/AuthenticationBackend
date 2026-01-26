package com.project.softwarearchi.model;

import java.util.UUID;

public class Credential {
    private String id;
    private UUID uid;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public UUID getUid() {
        return uid;
    }

    public void setUid(UUID uid) {
        this.uid = uid;
    }

}
