package com.example.myapplication.models;

import java.util.ArrayList;
import java.util.List;

public class Organizations {

    private String id;
    private String name;
    private String displayName;
    private String desc;
    private String url;
    private String website;
    private String teamType;
    private String logoHash;
    private String logoUrl;

    public String getDesc() {
        return desc;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getLogoHash() {
        return logoHash;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public String getName() {
        return name;
    }

    public String getTeamType() {
        return teamType;
    }

    public String getUrl() {
        return url;
    }

    public String getWebsite() {
        return website;
    }


    public void setDesc(String desc) {
        this.desc = desc;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public void setLogoHash(String logoHash) {
        this.logoHash = logoHash;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setTeamType(String teamType) {
        this.teamType = teamType;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setWebsite(String website) {
        this.website = website;
    }
}
