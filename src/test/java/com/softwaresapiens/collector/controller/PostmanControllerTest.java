package com.softwaresapiens.collector.controller;

import com.softwaresapiens.collector.dto.CollectionSummary;
import com.softwaresapiens.collector.dto.EnvironmentSummary;
import com.softwaresapiens.collector.service.PostmanExportService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@WebFluxTest(PostmanController.class)
@TestPropertySource(properties = {
        "postman.api.base-url=http://localhost",
        "postman.api.key=test-key",
        "export.output.path=/tmp"
})
class PostmanControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private PostmanExportService postmanExportService;

    @Test
    void testExportAllCollections_Success() {
        // Arrange
        String expectedResponse = "Colección 'Test Collection' exportada a: /path/to/file.json";
        when(postmanExportService.exportAllCollections())
                .thenReturn(Mono.just(expectedResponse));

        // Act & Assert
        webTestClient.get()
                .uri("/api/postman/collections/export-all")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .isEqualTo(expectedResponse);
    }

    @Test
    void testExportCollectionById_Success() {
        // Arrange
        String collectionId = "test-collection-id";
        String expectedResponse = "/path/to/exported/collection.json";
        when(postmanExportService.exportCollectionById(collectionId))
                .thenReturn(Mono.just(expectedResponse));

        // Act & Assert
        webTestClient.get()
                .uri("/api/postman/collections/{collectionId}/export", collectionId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .isEqualTo(expectedResponse);
    }

    @Test
    void testExportAllCollections_Error() {
        // Arrange
        when(postmanExportService.exportAllCollections())
                .thenReturn(Mono.error(new RuntimeException("API Error")));

        // Act & Assert
        webTestClient.get()
                .uri("/api/postman/collections/export-all")
                .exchange()
                .expectStatus().is5xxServerError()
                .expectBody(String.class)
                .isEqualTo("Error exportando colecciones");
    }

    @Test
    void testExportCollectionById_Error() {
        // Arrange
        String collectionId = "invalid-id";
        when(postmanExportService.exportCollectionById(anyString()))
                .thenReturn(Mono.error(new RuntimeException("Collection not found")));

        // Act & Assert
        webTestClient.get()
                .uri("/api/postman/collections/{collectionId}/export", collectionId)
                .exchange()
                .expectStatus().is5xxServerError()
                .expectBody(String.class)
                .isEqualTo("Error exportando colección con ID: " + collectionId);
    }

    @Test
    void testGetCollectionsList_Success() {
        // Arrange
        List<CollectionSummary> expectedCollections = List.of(
                new CollectionSummary("collection-1", "Test Collection 1", "uid-1"),
                new CollectionSummary("collection-2", "Test Collection 2", "uid-2")
        );
        when(postmanExportService.getCollectionsList())
                .thenReturn(Mono.just(expectedCollections));

        // Act & Assert
        webTestClient.get()
                .uri("/api/postman/collections/list")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(CollectionSummary.class)
                .hasSize(2)
                .contains(expectedCollections.toArray(new CollectionSummary[0]));
    }

    @Test
    void testGetCollectionsList_Error() {
        // Arrange
        when(postmanExportService.getCollectionsList())
                .thenReturn(Mono.error(new RuntimeException("API Error")));

        // Act & Assert
        webTestClient.get()
                .uri("/api/postman/collections/list")
                .exchange()
                .expectStatus().is5xxServerError();
    }

    @Test
    void testGetEnvironmentsList_Success() {
        // Arrange
        List<EnvironmentSummary> expectedEnvironments = List.of(
                new EnvironmentSummary("env-1", "Development", "env-uid-1", "Global"),
                new EnvironmentSummary("env-2", "Production", "env-uid-2", "Global")
        );
        when(postmanExportService.getEnvironmentsList())
                .thenReturn(Mono.just(expectedEnvironments));

        // Act & Assert
        webTestClient.get()
                .uri("/api/postman/environments/list")
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(EnvironmentSummary.class)
                .hasSize(2)
                .contains(expectedEnvironments.toArray(new EnvironmentSummary[0]));
    }

    @Test
    void testGetEnvironmentsList_Error() {
        // Arrange
        when(postmanExportService.getEnvironmentsList())
                .thenReturn(Mono.error(new RuntimeException("API Error")));

        // Act & Assert
        webTestClient.get()
                .uri("/api/postman/environments/list")
                .exchange()
                .expectStatus().is5xxServerError();
    }

    @Test
    void testExportAllEnvironments_Success() {
        // Arrange
        String expectedResponse = "Environment 'Dev' exportado a: /path/to/env.json";
        when(postmanExportService.exportAllEnvironments())
                .thenReturn(Mono.just(expectedResponse));

        // Act & Assert
        webTestClient.get()
                .uri("/api/postman/environments/export-all")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .isEqualTo(expectedResponse);
    }

    @Test
    void testExportCompleteWorkspace_Success() {
        // Arrange
        String expectedResponse = "=== EXPORTACIÓN COMPLETA ===\n\nCOLECCIONES:\nTest\n\nENVIRONMENTS:\nDev";
        when(postmanExportService.exportCompleteWorkspace())
                .thenReturn(Mono.just(expectedResponse));

        // Act & Assert
        webTestClient.get()
                .uri("/api/postman/workspace/export-all")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .isEqualTo(expectedResponse);
    }

    @Test
    void testExportEnvironmentById_Success() {
        // Arrange
        String environmentId = "test-environment-id";
        String expectedResponse = "/path/to/exported/Development_Environment.json";
        when(postmanExportService.exportEnvironmentById(environmentId))
                .thenReturn(Mono.just(expectedResponse));

        // Act & Assert
        webTestClient.get()
                .uri("/api/postman/environments/{environmentId}/export", environmentId)
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .isEqualTo(expectedResponse);
    }

    @Test
    void testExportEnvironmentById_Error() {
        // Arrange
        String environmentId = "invalid-environment-id";
        when(postmanExportService.exportEnvironmentById(anyString()))
                .thenReturn(Mono.error(new RuntimeException("Environment not found")));

        // Act & Assert
        webTestClient.get()
                .uri("/api/postman/environments/{environmentId}/export", environmentId)
                .exchange()
                .expectStatus().is5xxServerError()
                .expectBody(String.class)
                .isEqualTo("Error exportando environment con ID: " + environmentId);
    }

    @Test
    void testExportAllEnvironments_Error() {
        // Arrange
        when(postmanExportService.exportAllEnvironments())
                .thenReturn(Mono.error(new RuntimeException("API Error")));

        // Act & Assert
        webTestClient.get()
                .uri("/api/postman/environments/export-all")
                .exchange()
                .expectStatus().is5xxServerError()
                .expectBody(String.class)
                .isEqualTo("Error exportando environments");
    }

    @Test
    void testExportCompleteWorkspace_Error() {
        // Arrange
        when(postmanExportService.exportCompleteWorkspace())
                .thenReturn(Mono.error(new RuntimeException("Workspace export failed")));

        // Act & Assert
        webTestClient.get()
                .uri("/api/postman/workspace/export-all")
                .exchange()
                .expectStatus().is5xxServerError()
                .expectBody(String.class)
                .isEqualTo("Error exportando workspace completo");
    }
}
