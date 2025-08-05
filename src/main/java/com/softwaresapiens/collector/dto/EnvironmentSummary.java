package com.softwaresapiens.collector.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Objects;

@Schema(description = "Información resumida de un environment de Postman")
public class EnvironmentSummary {

    @Schema(description = "ID único del environment", example = "env123-456-789")
    private String id;

    @Schema(description = "Nombre descriptivo del environment", example = "Development")
    private String name;

    @Schema(description = "UID único del environment en Postman", example = "env-uid-12345")
    private String uid;

    @Schema(description = "Colección asociada (Global para environments globales)", example = "Global")
    private String collection; // Nombre o ID de la colección asociada

    public EnvironmentSummary() {}

    public EnvironmentSummary(String id, String name, String uid, String collection) {
        this.id = id;
        this.name = name;
        this.uid = uid;
        this.collection = collection;
    }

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

    public String getCollection() {
        return collection;
    }

    public void setCollection(String collection) {
        this.collection = collection;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EnvironmentSummary that = (EnvironmentSummary) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(name, that.name) &&
               Objects.equals(uid, that.uid) &&
               Objects.equals(collection, that.collection);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, uid, collection);
    }

    @Override
    public String toString() {
        return "EnvironmentSummary{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", uid='" + uid + '\'' +
                ", collection='" + collection + '\'' +
                '}';
    }
}
