# Microservicio de Productos · Spring Boot + Kubernetes + Azure

Microservicio REST de catálogo e inventario listo para la nube: se empaqueta en Docker, se despliega en Kubernetes con autoescalado y su infraestructura en Azure (AKS + ACR) está definida como código con Terraform.

![Java](https://img.shields.io/badge/Java_21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_3-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)
![Kubernetes](https://img.shields.io/badge/Kubernetes-326CE5?logo=kubernetes&logoColor=white)
![Terraform](https://img.shields.io/badge/Terraform-7B42BC?logo=terraform&logoColor=white)
![Azure](https://img.shields.io/badge/Azure_AKS-0078D4?logo=microsoftazure&logoColor=white)
[![CI](https://github.com/ronaldmanriqueing/productos-springboot-k8s/actions/workflows/ci.yml/badge.svg)](https://github.com/ronaldmanriqueing/productos-springboot-k8s/actions/workflows/ci.yml)

## Arquitectura

```
                 ┌──────────────── Azure (Terraform) ────────────────┐
  GitHub Actions │  ACR (imágenes)  ──AcrPull──▶  AKS (Kubernetes)    │
  build · test ──┼──▶ docker push                 ├─ Deployment API x2-5 (HPA)
  docker · kind  │                                ├─ Service
                 │                                └─ StatefulSet PostgreSQL
                 └───────────────────────────────────────────────────┘
```

## Funcionalidades

- CRUD de productos con validación (Bean Validation) y errores en formato **Problem Details (RFC 7807)**.
- Entradas y salidas de inventario sin permitir stock negativo; consulta de productos con stock bajo.
- Persistencia con **Spring Data JPA**: H2 en desarrollo y **PostgreSQL** en contenedores.
- Documentación **OpenAPI / Swagger UI** en `/swagger-ui.html`.
- Sondas `liveness` y `readiness` de **Spring Boot Actuator** para Kubernetes.
- Imagen Docker multietapa, liviana y sin usuario root.
- Manifiestos de Kubernetes con Kustomize: Deployment con rolling update, Service, ConfigMap, Secret, StatefulSet y **HorizontalPodAutoscaler**.
- Infraestructura en **Azure** con **Terraform**: grupo de recursos, Container Registry y clúster AKS con permiso `AcrPull`.
- Pipeline de CI que compila, prueba, construye la imagen, **la despliega en un clúster Kubernetes real (kind)** y hace una prueba de humo.

## Endpoints

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/productos?categoria=` | Lista productos |
| `GET` | `/api/productos/{id}` | Detalle |
| `GET` | `/api/productos/stock-bajo?umbral=5` | Productos por reponer |
| `POST` | `/api/productos` | Crea un producto |
| `PUT` | `/api/productos/{id}` | Actualiza nombre, categoría y precio |
| `POST` | `/api/productos/{id}/stock` | Entrada (+) o salida (−) de unidades |
| `DELETE` | `/api/productos/{id}` | Elimina |

## Cómo ejecutarlo

**Local (Java 21 + Maven):**

```bash
mvn spring-boot:run        # http://localhost:8080/swagger-ui.html
mvn verify                 # pruebas unitarias y de integración
```

**Con Docker Compose (API + PostgreSQL):**

```bash
docker compose up --build
```

**En Kubernetes (por ejemplo kind o minikube):**

```bash
docker build -t productos-api:latest .
kind load docker-image productos-api:latest
kubectl apply -k k8s/
kubectl -n productos port-forward svc/productos-api 8080:80
```

**En Azure (AKS):**

```bash
cd infra/terraform
terraform init
terraform apply -var="subscription_id=<tu-suscripcion>"
az acr build -r <acr> -t productos-api:1.0.0 ../..
cd ../../k8s && kustomize edit set image productos-api=<acr>.azurecr.io/productos-api:1.0.0
kubectl apply -k .
```

## Estructura

```
src/main/java/.../productos/
├── model/        # Entidad JPA y reglas de inventario
├── repository/   # Spring Data JPA
├── service/      # Lógica de negocio
├── dto/          # Contratos de entrada y salida
└── web/          # Controlador REST y manejo de errores
k8s/              # Manifiestos de Kubernetes (Kustomize)
infra/terraform/  # Infraestructura en Azure
```
