package com.softwaresapiens.collector.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.softwaresapiens.collector.config.ExportConfig;
import com.softwaresapiens.collector.config.PostmanConfig;
import com.softwaresapiens.collector.dto.CollectionSummary;
import com.softwaresapiens.collector.dto.EnvironmentSummary;
import com.softwaresapiens.collector.dto.PostmanCollectionResponse;
import com.softwaresapiens.collector.dto.PostmanCollectionsResponse;
import com.softwaresapiens.collector.dto.PostmanEnvironmentResponse;
import com.softwaresapiens.collector.dto.PostmanEnvironmentsResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class PostmanExportService {

    private static final Logger logger = LoggerFactory.getLogger(PostmanExportService.class);

    private final WebClient webClient;
    private final ExportConfig exportConfig;
    private final ObjectMapper objectMapper;

    @Autowired
    public PostmanExportService(PostmanConfig postmanConfig, ExportConfig exportConfig) {
        this.exportConfig = exportConfig;
        this.objectMapper = new ObjectMapper();

        // Configurar estrategias de intercambio para manejar respuestas grandes
        ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(16 * 1024 * 1024)) // 16MB
                .build();

        this.webClient = WebClient.builder()
                .baseUrl(postmanConfig.getApi().getBaseUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, "application/json")
                .defaultHeader("X-API-Key", postmanConfig.getApi().getKey())
                .exchangeStrategies(strategies)
                .build();
    }

    public Mono<String> exportAllCollections() {
        logger.info("Iniciando exportación de todas las colecciones");

        return getAllCollections()
                .flatMapMany(response -> Flux.fromIterable(response.getCollections()))
                .flatMap(collection -> exportCollectionById(collection.getId())
                        .map(filePath -> "Colección '" + collection.getName() + "' exportada a: " + filePath))
                .collectList()
                .map(results -> String.join("\n", results))
                .doOnSuccess(result -> logger.info("Exportación completada: {} colecciones",
                        result.split("\n").length))
                .doOnError(error -> logger.error("Error durante la exportación: ", error));
    }

    public Mono<String> exportAllEnvironments() {
        logger.info("Iniciando exportación de todos los environments");

        return getAllEnvironments()
                .flatMapMany(response -> Flux.fromIterable(response.getEnvironments()))
                .flatMap(environment -> exportEnvironmentById(environment.getId())
                        .map(filePath -> "Environment '" + environment.getName() + "' exportado a: " + filePath))
                .collectList()
                .map(results -> String.join("\n", results))
                .doOnSuccess(result -> logger.info("Exportación de environments completada: {} environments",
                        result.split("\n").length))
                .doOnError(error -> logger.error("Error durante la exportación de environments: ", error));
    }

    public Mono<String> exportCompleteWorkspace() {
        logger.info("Iniciando exportación completa del workspace (colecciones + environments)");

        return Mono.zip(
                exportAllCollections(),
                exportAllEnvironments()
        ).map(tuple -> {
            String collectionsResult = tuple.getT1();
            String environmentsResult = tuple.getT2();
            return "=== EXPORTACIÓN COMPLETA ===\n\n" +
                   "COLECCIONES:\n" + collectionsResult + "\n\n" +
                   "ENVIRONMENTS:\n" + environmentsResult;
        });
    }

    public Mono<List<CollectionSummary>> getCollectionsList() {
        logger.info("Obteniendo lista de colecciones");

        return getAllCollections()
                .map(response -> response.getCollections().stream()
                        .map(collection -> new CollectionSummary(
                                collection.getId(),
                                collection.getName(),
                                collection.getUid()
                        ))
                        .toList())
                .doOnSuccess(collections -> logger.info("Lista obtenida: {} colecciones", collections.size()))
                .doOnError(error -> logger.error("Error obteniendo lista de colecciones: ", error));
    }

    public Mono<List<EnvironmentSummary>> getEnvironmentsList() {
        logger.info("Obteniendo lista de environments");

        return getAllEnvironments()
                .map(response -> response.getEnvironments().stream()
                        .map(environment -> new EnvironmentSummary(
                                environment.getId(),
                                environment.getName(),
                                environment.getUid(),
                                "Global" // Los environments son globales, no específicos de colección
                        ))
                        .toList())
                .doOnSuccess(environments -> logger.info("Lista obtenida: {} environments", environments.size()))
                .doOnError(error -> logger.error("Error obteniendo lista de environments: ", error));
    }

    public Mono<String> exportCollectionById(String collectionId) {
        logger.info("Exportando colección con ID: {}", collectionId);

        return webClient.get()
                .uri("/collections/{id}", collectionId)
                .retrieve()
                .bodyToMono(PostmanCollectionResponse.class)
                .map(response -> {
                    String collectionName = extractCollectionName(response.getCollection());
                    return saveCollectionToFile(response.getCollection(), collectionId, collectionName);
                })
                .doOnSuccess(filePath -> logger.info("Colección exportada a: {}", filePath))
                .doOnError(error -> logger.error("Error exportando colección {}: ", collectionId, error));
    }

    public Mono<String> exportEnvironmentById(String environmentId) {
        logger.info("Exportando environment con ID: {}", environmentId);

        return webClient.get()
                .uri("/environments/{id}", environmentId)
                .retrieve()
                .bodyToMono(PostmanEnvironmentResponse.class)
                .map(response -> {
                    String environmentName = extractEnvironmentName(response.getEnvironment());
                    return saveEnvironmentToFile(response.getEnvironment(), environmentId, environmentName);
                })
                .doOnSuccess(filePath -> logger.info("Environment exportado a: {}", filePath))
                .doOnError(error -> logger.error("Error exportando environment {}: ", environmentId, error));
    }

    private Mono<PostmanCollectionsResponse> getAllCollections() {
        return webClient.get()
                .uri("/collections")
                .retrieve()
                .bodyToMono(PostmanCollectionsResponse.class);
    }

    private Mono<PostmanEnvironmentsResponse> getAllEnvironments() {
        return webClient.get()
                .uri("/environments")
                .retrieve()
                .bodyToMono(PostmanEnvironmentsResponse.class);
    }

    private String extractCollectionName(Object collection) {
        try {
            // Convertir el objeto a Map para extraer el nombre
            @SuppressWarnings("unchecked")
            Map<String, Object> collectionMap = (Map<String, Object>) collection;

            if (collectionMap.containsKey("info")) {
                @SuppressWarnings("unchecked")
                Map<String, Object> info = (Map<String, Object>) collectionMap.get("info");

                if (info.containsKey("name")) {
                    String name = (String) info.get("name");
                    // Limpiar el nombre para que sea válido como nombre de archivo
                    return sanitizeFileName(name);
                }
            }

            // Si no se puede extraer el nombre, usar un nombre por defecto
            return "collection";
        } catch (Exception e) {
            logger.warn("No se pudo extraer el nombre de la colección, usando nombre por defecto", e);
            return "collection";
        }
    }

    private String extractEnvironmentName(Object environment) {
        try {
            // Convertir el objeto a Map para extraer el nombre
            @SuppressWarnings("unchecked")
            Map<String, Object> environmentMap = (Map<String, Object>) environment;

            if (environmentMap.containsKey("name")) {
                String name = (String) environmentMap.get("name");
                // Limpiar el nombre para que sea válido como nombre de archivo
                return sanitizeFileName(name);
            }

            // Si no se puede extraer el nombre, usar un nombre por defecto
            return "environment";
        } catch (Exception e) {
            logger.warn("No se pudo extraer el nombre del environment, usando nombre por defecto", e);
            return "environment";
        }
    }

    private String sanitizeFileName(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return "collection";
        }

        // Reemplazar caracteres no válidos para nombres de archivo
        return fileName.trim()
                .replaceAll("[\\\\/:*?\"<>|]", "_")  // Caracteres no válidos en Windows
                .replaceAll("\\s+", "_")              // Espacios múltiples por guión bajo
                .replaceAll("_{2,}", "_")             // Múltiples guiones bajos por uno solo
                .replaceAll("^_|_$", "");             // Remover guiones bajos al inicio/final
    }

    private String saveCollectionToFile(Object collection, String collectionId, String collectionName) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = String.format("postman_collection_%s_%s.json", collectionName, timestamp);
            Path outputPath = Paths.get(exportConfig.getOutput().getPath(), fileName);

            // Crear directorio si no existe
            Files.createDirectories(outputPath.getParent());

            // Escribir archivo JSON
            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(outputPath.toFile(), collection);

            return outputPath.toString();
        } catch (IOException e) {
            throw new RuntimeException("Error guardando colección: " + e.getMessage(), e);
        }
    }

    private String saveEnvironmentToFile(Object environment, String environmentId, String environmentName) {
        try {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String fileName = String.format("postman_environment_%s_%s.json", environmentName, timestamp);
            Path outputPath = Paths.get(exportConfig.getOutput().getPath(), fileName);

            // Crear directorio si no existe
            Files.createDirectories(outputPath.getParent());

            // Escribir archivo JSON
            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(outputPath.toFile(), environment);

            return outputPath.toString();
        } catch (IOException e) {
            throw new RuntimeException("Error guardando environment: " + e.getMessage(), e);
        }
    }
}
