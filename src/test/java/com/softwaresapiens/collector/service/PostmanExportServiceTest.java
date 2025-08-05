package com.softwaresapiens.collector.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.softwaresapiens.collector.config.ExportConfig;
import com.softwaresapiens.collector.config.PostmanConfig;
import com.softwaresapiens.collector.dto.CollectionSummary;
import com.softwaresapiens.collector.dto.EnvironmentSummary;
import com.softwaresapiens.collector.dto.PostmanCollectionResponse;
import com.softwaresapiens.collector.dto.PostmanCollectionsResponse;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import reactor.test.StepVerifier;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostmanExportServiceTest {

    private MockWebServer mockWebServer;
    private PostmanExportService postmanExportService;
    private PostmanConfig postmanConfig;
    private ExportConfig exportConfig;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        // Configurar PostmanConfig
        postmanConfig = new PostmanConfig();
        PostmanConfig.Api api = new PostmanConfig.Api();
        api.setBaseUrl(mockWebServer.url("/").toString());
        api.setKey("test-api-key");
        postmanConfig.setApi(api);

        // Configurar ExportConfig
        exportConfig = new ExportConfig();
        ExportConfig.Output output = new ExportConfig.Output();
        output.setPath(tempDir.toString());
        exportConfig.setOutput(output);

        postmanExportService = new PostmanExportService(postmanConfig, exportConfig);
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void testExportCollectionById_Success() {
        // Arrange
        String collectionId = "test-collection-id";
        String mockCollectionJson = """
            {
                "collection": {
                    "info": {
                        "name": "Test Collection",
                        "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
                    },
                    "item": []
                }
            }""";

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockCollectionJson)
                .addHeader("Content-Type", "application/json"));

        // Act & Assert
        StepVerifier.create(postmanExportService.exportCollectionById(collectionId))
                .assertNext(filePath -> {
                    assertNotNull(filePath);
                    assertTrue(filePath.contains("Test_Collection")); // Ahora verifica el nombre sanitizado
                    assertTrue(filePath.endsWith(".json"));
                    assertTrue(filePath.contains("postman_collection_"));
                })
                .verifyComplete();
    }

    @Test
    void testExportAllCollections_Success() {
        // Arrange
        String mockCollectionsResponse = """
            {
                "collections": [
                    {
                        "id": "collection-1",
                        "name": "Collection 1",
                        "uid": "uid-1"
                    },
                    {
                        "id": "collection-2",
                        "name": "Collection 2",
                        "uid": "uid-2"
                    }
                ]
            }""";

        String mockCollection1 = """
            {
                "collection": {
                    "info": {
                        "name": "Collection 1",
                        "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
                    },
                    "item": []
                }
            }""";

        String mockCollection2 = """
            {
                "collection": {
                    "info": {
                        "name": "Collection 2",
                        "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
                    },
                    "item": []
                }
            }""";

        // Mock responses
        mockWebServer.enqueue(new MockResponse()
                .setBody(mockCollectionsResponse)
                .addHeader("Content-Type", "application/json"));

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockCollection1)
                .addHeader("Content-Type", "application/json"));

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockCollection2)
                .addHeader("Content-Type", "application/json"));

        // Act & Assert
        StepVerifier.create(postmanExportService.exportAllCollections())
                .assertNext(result -> {
                    assertNotNull(result);
                    assertTrue(result.contains("Collection 1"));
                    assertTrue(result.contains("Collection 2"));
                    assertTrue(result.contains("exportada a:"));
                })
                .verifyComplete();
    }

    @Test
    void testExportCollectionById_ApiError() {
        // Arrange
        String collectionId = "invalid-collection-id";

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(404)
                .setBody("Collection not found"));

        // Act & Assert
        StepVerifier.create(postmanExportService.exportCollectionById(collectionId))
                .verifyError();
    }

    @Test
    void testGetCollectionsList_Success() {
        // Arrange
        String mockCollectionsResponse = """
            {
                "collections": [
                    {
                        "id": "collection-1",
                        "name": "Test Collection 1",
                        "uid": "uid-1"
                    },
                    {
                        "id": "collection-2",
                        "name": "Test Collection 2",
                        "uid": "uid-2"
                    }
                ]
            }""";

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockCollectionsResponse)
                .addHeader("Content-Type", "application/json"));

        // Act & Assert
        StepVerifier.create(postmanExportService.getCollectionsList())
                .assertNext(collections -> {
                    assertEquals(2, collections.size());
                    assertEquals("collection-1", collections.get(0).getId());
                    assertEquals("Test Collection 1", collections.get(0).getName());
                    assertEquals("uid-1", collections.get(0).getUid());
                    assertEquals("collection-2", collections.get(1).getId());
                    assertEquals("Test Collection 2", collections.get(1).getName());
                    assertEquals("uid-2", collections.get(1).getUid());
                })
                .verifyComplete();
    }

    @Test
    void testGetEnvironmentsList_Success() {
        // Arrange
        String mockEnvironmentsResponse = """
            {
                "environments": [
                    {
                        "id": "env-1",
                        "name": "Development",
                        "uid": "env-uid-1"
                    },
                    {
                        "id": "env-2",
                        "name": "Production",
                        "uid": "env-uid-2"
                    }
                ]
            }""";

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockEnvironmentsResponse)
                .addHeader("Content-Type", "application/json"));

        // Act & Assert
        StepVerifier.create(postmanExportService.getEnvironmentsList())
                .assertNext(environments -> {
                    assertEquals(2, environments.size());
                    assertEquals("env-1", environments.get(0).getId());
                    assertEquals("Development", environments.get(0).getName());
                    assertEquals("env-uid-1", environments.get(0).getUid());
                    assertEquals("Global", environments.get(0).getCollection());
                    assertEquals("env-2", environments.get(1).getId());
                    assertEquals("Production", environments.get(1).getName());
                    assertEquals("env-uid-2", environments.get(1).getUid());
                    assertEquals("Global", environments.get(1).getCollection());
                })
                .verifyComplete();
    }

    @Test
    void testGetCollectionsList_ApiError() {
        // Arrange
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(401)
                .setBody("Unauthorized"));

        // Act & Assert
        StepVerifier.create(postmanExportService.getCollectionsList())
                .verifyError();
    }

    @Test
    void testGetEnvironmentsList_ApiError() {
        // Arrange
        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(500)
                .setBody("Internal Server Error"));

        // Act & Assert
        StepVerifier.create(postmanExportService.getEnvironmentsList())
                .verifyError();
    }

    @Test
    void testExportEnvironmentById_Success() {
        // Arrange
        String environmentId = "test-environment-id";
        String mockEnvironmentJson = """
            {
                "environment": {
                    "id": "test-environment-id",
                    "name": "Development Environment",
                    "values": [
                        {
                            "key": "base_url",
                            "value": "https://api-dev.example.com",
                            "enabled": true
                        }
                    ]
                }
            }""";

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockEnvironmentJson)
                .addHeader("Content-Type", "application/json"));

        // Act & Assert
        StepVerifier.create(postmanExportService.exportEnvironmentById(environmentId))
                .assertNext(filePath -> {
                    assertNotNull(filePath);
                    assertTrue(filePath.contains("Development_Environment")); // Verifica el nombre sanitizado
                    assertTrue(filePath.endsWith(".json"));
                    assertTrue(filePath.contains("postman_environment_"));
                })
                .verifyComplete();
    }

    @Test
    void testExportEnvironmentById_ApiError() {
        // Arrange
        String environmentId = "invalid-environment-id";

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(404)
                .setBody("Environment not found"));

        // Act & Assert
        StepVerifier.create(postmanExportService.exportEnvironmentById(environmentId))
                .verifyError();
    }

    @Test
    void testExportAllEnvironments_Success() {
        // Arrange
        String mockEnvironmentsResponse = """
            {
                "environments": [
                    {
                        "id": "env-1",
                        "name": "Development",
                        "uid": "env-uid-1"
                    },
                    {
                        "id": "env-2",
                        "name": "Production",
                        "uid": "env-uid-2"
                    }
                ]
            }""";

        String mockEnvironment1 = """
            {
                "environment": {
                    "id": "env-1",
                    "name": "Development",
                    "values": []
                }
            }""";

        String mockEnvironment2 = """
            {
                "environment": {
                    "id": "env-2",
                    "name": "Production",
                    "values": []
                }
            }""";

        // Mock responses
        mockWebServer.enqueue(new MockResponse()
                .setBody(mockEnvironmentsResponse)
                .addHeader("Content-Type", "application/json"));

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockEnvironment1)
                .addHeader("Content-Type", "application/json"));

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockEnvironment2)
                .addHeader("Content-Type", "application/json"));

        // Act & Assert
        StepVerifier.create(postmanExportService.exportAllEnvironments())
                .assertNext(result -> {
                    assertNotNull(result);
                    assertTrue(result.contains("Development"));
                    assertTrue(result.contains("Production"));
                    assertTrue(result.contains("exportado a:"));
                })
                .verifyComplete();
    }
}
