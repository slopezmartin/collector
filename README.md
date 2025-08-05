# Postman Collections Exporter

Una aplicación Spring Boot que permite exportar colecciones y environments de Postman desde una cuenta gratuita, generando archivos JSON que pueden ser importados posteriormente por otros miembros del equipo.

## 📋 Requisitos del Sistema

### Requisitos Mínimos
- **Java 21** o superior
- **Gradle 8.x** (incluido en el proyecto)
- **Conexión a Internet** (para acceder a la API de Postman)

### Sistemas Operativos Soportados
- Windows 10/11
- macOS 10.15+
- Linux (Ubuntu 18.04+, CentOS 7+)

## 🚀 Instalación y Configuración

### 1. Clonar el Proyecto

```bash
git clone <url-del-repositorio>
cd collector
```

### 2. Configurar Variables de Entorno

Edita el archivo `src/main/resources/application.properties`:

```properties
# Configuración de la API de Postman
postman.api.base-url=https://api.getpostman.com
postman.api.key=TU_API_KEY_AQUI

# Configuración de exportación
export.output.path=${user.home}/Downloads
```

### 3. Obtener API Key de Postman

#### Paso a paso para obtener tu API Key:

1. **Accede a Postman Web**: Ve a [https://web.postman.co/](https://web.postman.co/)

2. **Inicia sesión** en tu cuenta de Postman

3. **Ve a Settings**: 
   - Haz clic en tu avatar (esquina superior derecha)
   - Selecciona "Settings"

4. **Genera una API Key**:
   - Ve a la pestaña "API keys"
   - Haz clic en "Generate API Key"
   - Dale un nombre descriptivo (ej: "Collections Exporter")
   - Copia la clave generada

5. **Configura la aplicación**:
   - Reemplaza `TU_API_KEY_AQUI` en `application.properties` con tu API key

#### ⚠️ Importante sobre API Keys
- **Guarda tu API key en un lugar seguro**
- **No la compartas públicamente**
- **La API key da acceso a todas tus colecciones**
- **Puedes revocarla en cualquier momento desde Postman**

### 4. Ejecutar la Aplicación

#### Usando Gradle (Recomendado)
```bash
# En Windows
./gradlew.bat bootRun

# En Linux/macOS
./gradlew bootRun
```

#### Usando JAR
```bash
# Compilar
./gradlew build

# Ejecutar
java -jar build/libs/collector-0.0.1-SNAPSHOT.jar
```

La aplicación estará disponible en: `http://localhost:8080`

## 📁 Configuración de Rutas de Exportación

### Configuración por Defecto
Los archivos se exportan a la carpeta **Downloads** del usuario:
- **Windows**: `C:\Users\<usuario>\Downloads`
- **macOS**: `/Users/<usuario>/Downloads`
- **Linux**: `/home/<usuario>/Downloads`

### Personalizar Ruta de Exportación
Modifica la propiedad en `application.properties`:

```properties
# Ejemplos de rutas personalizadas:

# Windows
export.output.path=C:\\proyectos\\postman-exports

# Linux/macOS
export.output.path=/home/usuario/postman-exports

# Ruta relativa
export.output.path=./exports
```

## 🔌 Endpoints de la API

### Colecciones

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/postman/collections/list` | Lista todas las colecciones |
| `GET` | `/api/postman/collections/export-all` | Exporta todas las colecciones |
| `GET` | `/api/postman/collections/{id}/export` | Exporta una colección específica |

### Environments

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/postman/environments/list` | Lista todos los environments |
| `GET` | `/api/postman/environments/export-all` | Exporta todos los environments |
| `GET` | `/api/postman/environments/{id}/export` | Exporta un environment específico |

### Workspace Completo

| Método | Endpoint | Descripción |
|--------|----------|-------------|
| `GET` | `/api/postman/workspace/export-all` | Exporta colecciones + environments |

## 📊 Ejemplos de Uso

### 1. Listar Colecciones Disponibles
```bash
curl -X GET http://localhost:8080/api/postman/collections/list
```

**Respuesta:**
```json
[
  {
    "id": "abc123",
    "name": "API de Usuarios",
    "uid": "uid-12345"
  },
  {
    "id": "def456",
    "name": "Tests E2E",
    "uid": "uid-67890"
  }
]
```

### 2. Exportar Todas las Colecciones
```bash
curl -X GET http://localhost:8080/api/postman/collections/export-all
```

### 3. Exportar Workspace Completo
```bash
curl -X GET http://localhost:8080/api/postman/workspace/export-all
```

## 📄 Archivos Generados

### Formato de Nombres
Los archivos se generan con nombres descriptivos:

```
📁 Downloads/
├── postman_collection_API_de_Usuarios_20250805_143022.json
├── postman_collection_Tests_E2E_20250805_143023.json
├── postman_environment_Development_20250805_143024.json
└── postman_environment_Production_20250805_143025.json
```

### Importar en Postman
1. Abre Postman
2. Haz clic en "Import"
3. Selecciona los archivos JSON generados
4. ¡Listo! Tus colecciones y environments estarán disponibles

## 🧪 Ejecutar Tests

```bash
# Ejecutar todos los tests
./gradlew test

# Ver reportes de tests
# Los reportes se generan en: build/reports/tests/test/index.html
```

## 🛠️ Desarrollo

### Estructura del Proyecto
```
src/
├── main/
│   ├── java/com/softwaresapiens/collector/
│   │   ├── CollectorApplication.java     # Aplicación principal
│   │   ├── config/                       # Configuraciones
│   │   ├── controller/                   # Controladores REST
│   │   ├── dto/                         # Objetos de transferencia
│   │   └── service/                     # Lógica de negocio
│   └── resources/
│       └── application.properties       # Configuración
└── test/                               # Tests unitarios
```

### Tecnologías Utilizadas
- **Spring Boot 3.5.4** - Framework principal
- **Spring WebFlux** - Cliente HTTP reactivo
- **Jackson** - Serialización JSON
- **JUnit 5** - Tests unitarios
- **MockWebServer** - Mocking para tests

## ❓ Solución de Problemas

### Error: "Failed to load ApplicationContext"
**Causa**: Falta configurar la API key
**Solución**: Verifica que `postman.api.key` esté configurada en `application.properties`

### Error: "DataBufferLimitException"
**Causa**: Respuesta de API muy grande
**Solución**: La aplicación ya maneja respuestas de hasta 16MB automáticamente

### Error: "401 Unauthorized"
**Causa**: API key inválida o expirada
**Solución**: Genera una nueva API key en Postman

### Archivos no se crean
**Causa**: Permisos insuficientes en la carpeta de destino
**Solución**: Verifica permisos de escritura o cambia la ruta de exportación

## 📞 Soporte

Para reportar problemas o solicitar características:
1. Crear un issue en el repositorio
2. Incluir logs de error
3. Especificar sistema operativo y versión de Java

## 📄 Licencia

Este proyecto está bajo la licencia MIT. Ver archivo `LICENSE` para más detalles.

---

**¡Comparte tus colecciones de Postman fácilmente con tu equipo!** 🚀
