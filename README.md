# digital-signature-service

Unified digital signature service — a multi-module Spring Boot application providing a provider-agnostic facade for digital signature operations.

## Modules

| Module | Description |
|--------|-------------|
| `digital-signature-service-api` | DTOs and interfaces shared between modules and clients |
| `digital-signature-service-core` | Business logic and provider implementations |
| `digital-signature-service-client` | Feign client for cross-service HTTP integration |
| `digital-signature-service-app` | Runnable Spring Boot assembly (depends on core) |

## Provider configuration

The active DSO provider is controlled by the `digital-signature.provider` property:

| Value | Description |
|-------|-------------|
| `stub` | Mock/no-op implementation — default for local and CI environments |
| `asan` | ASAN IMZA integration (AZ production) |
| `nop` | Disabled — all operations return success without side effects |

## Build

```shell
mvn clean package -P nexus
```

```shell
docker build -t digital-signature-service .
```

## Helm

```shell
helm install digital-signature-service digital-signature-service-app/deploy-templates
```

## License

Licensed under the [Apache License 2.0](LICENSE-2.0).
