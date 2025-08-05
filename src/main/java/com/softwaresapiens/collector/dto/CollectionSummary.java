package com.softwaresapiens.collector.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Objects;

@Schema(description = "Información resumida de una colección de Postman")
public class CollectionSummary {

    @Schema(description = "ID único de la colección", example = "abc123-def456-ghi789")
    private String id;

    @Schema(description = "Nombre descriptivo de la colección", example = "API de Usuarios")
    private String name;

    @Schema(description = "UID único de la colección en Postman", example = "uid-12345-67890")
    private String uid;

    public CollectionSummary() {}

    public CollectionSummary(String id, String name, String uid) {
        this.id = id;
        this.name = name;
        this.uid = uid;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CollectionSummary that = (CollectionSummary) o;
        return Objects.equals(id, that.id) &&
               Objects.equals(name, that.name) &&
               Objects.equals(uid, that.uid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, uid);
    }

    @Override
    public String toString() {
        return "CollectionSummary{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", uid='" + uid + '\'' +
                '}';
    }
}
