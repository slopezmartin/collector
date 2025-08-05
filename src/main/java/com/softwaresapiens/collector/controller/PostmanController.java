package com.softwaresapiens.collector.controller;

import com.softwaresapiens.collector.dto.CollectionSummary;
import com.softwaresapiens.collector.dto.EnvironmentSummary;
import com.softwaresapiens.collector.service.PostmanExportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/api/postman")
@Tag(name = "Postman Collections Exporter",
     description = "API para exportar colecciones y environments de Postman")
public class PostmanController {

    private final PostmanExportService postmanExportService;

    @Autowired
    public PostmanController(PostmanExportService postmanExportService) {
        this.postmanExportService = postmanExportService;
    }

    @Operation(
        summary = "Exportar todas las colecciones",
        description = "Exporta todas las colecciones de Postman disponibles en la cuenta. Los archivos se guardan con nombres descriptivos en la carpeta de descargas."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Colecciones exportadas exitosamente",
            content = @Content(
                mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "Colección 'API de Usuarios' exportada a: C:\\Users\\user\\Downloads\\postman_collection_API_de_Usuarios_20250805_143022.json\nColección 'Tests E2E' exportada a: C:\\Users\\user\\Downloads\\postman_collection_Tests_E2E_20250805_143023.json"
                )
            )
        ),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/collections/export-all")
    public Mono<ResponseEntity<String>> exportAllCollections() {
        return postmanExportService.exportAllCollections()
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.internalServerError()
                        .body("Error exportando colecciones"));
    }

    @Operation(
        summary = "Exportar colección específica",
        description = "Exporta una colección específica de Postman usando su ID. El archivo se guarda con el nombre de la colección."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Colección exportada exitosamente",
            content = @Content(
                mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "C:\\Users\\user\\Downloads\\postman_collection_API_de_Usuarios_20250805_143022.json"
                )
            )
        ),
        @ApiResponse(responseCode = "404", description = "Colección no encontrada"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/collections/{collectionId}/export")
    public Mono<ResponseEntity<String>> exportCollectionById(
            @Parameter(description = "ID único de la colección a exportar", example = "abc123-def456-ghi789")
            @PathVariable String collectionId) {
        return postmanExportService.exportCollectionById(collectionId)
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.internalServerError()
                        .body("Error exportando colección con ID: " + collectionId));
    }

    @Operation(
        summary = "Exportar todos los environments",
        description = "Exporta todos los environments de Postman disponibles en la cuenta. Los archivos se guardan con nombres descriptivos."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Environments exportados exitosamente",
            content = @Content(
                mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "Environment 'Development' exportado a: C:\\Users\\user\\Downloads\\postman_environment_Development_20250805_143024.json\nEnvironment 'Production' exportado a: C:\\Users\\user\\Downloads\\postman_environment_Production_20250805_143025.json"
                )
            )
        ),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/environments/export-all")
    public Mono<ResponseEntity<String>> exportAllEnvironments() {
        return postmanExportService.exportAllEnvironments()
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.internalServerError()
                        .body("Error exportando environments"));
    }

    @Operation(
        summary = "Exportar environment específico",
        description = "Exporta un environment específico de Postman usando su ID. El archivo se guarda con el nombre del environment."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Environment exportado exitosamente",
            content = @Content(
                mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "C:\\Users\\user\\Downloads\\postman_environment_Development_20250805_143024.json"
                )
            )
        ),
        @ApiResponse(responseCode = "404", description = "Environment no encontrado"),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/environments/{environmentId}/export")
    public Mono<ResponseEntity<String>> exportEnvironmentById(
            @Parameter(description = "ID único del environment a exportar", example = "env123-456-789")
            @PathVariable String environmentId) {
        return postmanExportService.exportEnvironmentById(environmentId)
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.internalServerError()
                        .body("Error exportando environment con ID: " + environmentId));
    }

    @Operation(
        summary = "Exportar workspace completo",
        description = "Exporta todas las colecciones y environments del workspace de Postman. Es la opción más completa para compartir todo el proyecto."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Workspace exportado exitosamente",
            content = @Content(
                mediaType = "text/plain",
                examples = @ExampleObject(
                    value = "=== EXPORTACIÓN COMPLETA ===\n\nCOLECCIONES:\nColección 'API de Usuarios' exportada a: C:\\Users\\user\\Downloads\\postman_collection_API_de_Usuarios_20250805_143022.json\n\nENVIRONMENTS:\nEnvironment 'Development' exportado a: C:\\Users\\user\\Downloads\\postman_environment_Development_20250805_143024.json"
                )
            )
        ),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/workspace/export-all")
    public Mono<ResponseEntity<String>> exportCompleteWorkspace() {
        return postmanExportService.exportCompleteWorkspace()
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.internalServerError()
                        .body("Error exportando workspace completo"));
    }

    @Operation(
        summary = "Listar colecciones disponibles",
        description = "Obtiene una lista de todas las colecciones disponibles en la cuenta de Postman con sus IDs y nombres."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista de colecciones obtenida exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = CollectionSummary.class),
                examples = @ExampleObject(
                    value = "[{\"id\":\"abc123\",\"name\":\"API de Usuarios\",\"uid\":\"uid-12345\"},{\"id\":\"def456\",\"name\":\"Tests E2E\",\"uid\":\"uid-67890\"}]"
                )
            )
        ),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/collections/list")
    public Mono<ResponseEntity<List<CollectionSummary>>> getCollectionsList() {
        return postmanExportService.getCollectionsList()
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.internalServerError().build());
    }

    @Operation(
        summary = "Listar environments disponibles",
        description = "Obtiene una lista de todos los environments disponibles en la cuenta de Postman con sus IDs y nombres."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Lista de environments obtenida exitosamente",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = EnvironmentSummary.class),
                examples = @ExampleObject(
                    value = "[{\"id\":\"env123\",\"name\":\"Development\",\"uid\":\"env-uid-1\",\"collection\":\"Global\"},{\"id\":\"env456\",\"name\":\"Production\",\"uid\":\"env-uid-2\",\"collection\":\"Global\"}]"
                )
            )
        ),
        @ApiResponse(responseCode = "500", description = "Error interno del servidor")
    })
    @GetMapping("/environments/list")
    public Mono<ResponseEntity<List<EnvironmentSummary>>> getEnvironmentsList() {
        return postmanExportService.getEnvironmentsList()
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.internalServerError().build());
    }
}
