package com.softwaresapiens.collector.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PostmanEnvironmentsResponse {

    private List<EnvironmentInfo> environments;

    public List<EnvironmentInfo> getEnvironments() {
        return environments;
    }

    public void setEnvironments(List<EnvironmentInfo> environments) {
        this.environments = environments;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EnvironmentInfo {
        private String id;
        private String name;
        private String uid;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getUid() {
            return uid;
        }

        public void setUid(String uid) {
            this.uid = uid;
        }
    }
}
