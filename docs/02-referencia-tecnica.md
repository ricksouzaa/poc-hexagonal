# 02 — Referência técnica

Fatos para implementação e integração. Narrativa e limites de produto: [01-visao-geral.md](01-visao-geral.md). Dados e DDL: [04-modelo-dados.md](04-modelo-dados.md).

---

## Stack

| Item | Valor |
|------|--------|
| Java | **21** (`pom.xml`; `maven-enforcer-plugin` exige `>=21`) |
| Spring Boot | **4.0.5** |
| Spring Cloud | **2025.1.1** (Oakwood — OpenFeign no BOM) |
| JPA / Hibernate | Hibernate **7.2.x** (via Boot 4) |
| Banco (padrão) | H2 em memória `jdbc:h2:mem:hexagonal` |
| OpenAPI | Springdoc **3.0.3** |
| Validação | Jakarta Validation |
| MapStruct | **1.6.3** + Lombok — `@Mapper(componentModel = "spring")`; no Maven, ordem dos annotation processors: **Lombok → lombok-mapstruct-binding → mapstruct-processor**. Os mappers são só `toModel`/`toDto`; para montar o `Customer`, o MapStruct usa o builder do domínio, então o `build()` valida |
| Lombok | Também no núcleo: `Customer` usa `@Builder(toBuilder = true)` no construtor que valida, e `@Getter` sem setters |
| ArchUnit | **1.3.0** (test) — `ArchitectureTest` garante a regra de dependência |

---

## Pacotes (hexagonal)

```
poc.hexagonal
├── core                                # o hexágono (núcleo)
│   ├── application                     # camada de aplicação, um pacote por contexto
│   │   └── customer                    # CustomerService + ports.in / ports.out
│   ├── domains                         # camada de domínio, um pacote por contexto
│   │   └── customer                    # Customer (builder que valida), Address, CustomerValidator, exceptions
│   └── exceptions                      # CoreException → NotFound / BusinessRule / Unavailable
├── adapters.in.rest                    # CustomerResource, DTOs, mapper, exception handler
├── adapters.out                        # persistência JPA, ViaCEP + BrasilAPI (Feign), AddressLocatorAdapter
└── infrastructure                      # @Configuration (CustomerConfig), SpringDoc
```

---

## Regras no domínio

- CPF: normalizado para dígitos, 11 dígitos e dígitos verificadores válidos (`CustomerValidator`, chamado no `build()`; DTO continua com `@Size(11)`).
- CEP: normalizado para dígitos e com 8 dígitos (`CustomerValidator`, chamado no construtor do `Address`).
- `Customer`: imutável; só nasce por `Customer.builder()...build()` (Lombok `@Builder` no construtor), e o `build()` valida nome, CPF e endereço e gera o id (UUID) quando não informado. Alteração = `toBuilder()...build()` (mesmo id). A persistência reconstrói pelo builder passando o id.
- `CustomerService` (um serviço com todos os casos de uso) orquestra: no `register` e no `update`, o endereço vem de `AddressLocatorPort` (ViaCEP primário; BrasilAPI v1 só em falha técnica — ver seção CEP abaixo).

---

## DTOs REST

**Request**

| Campo | Obrigatório | Nota |
|--------|-------------|------|
| `name` | sim | |
| `taxIdNumber` | sim | 11 chars |
| `birthday` | não | `LocalDate` → ISO date no JSON |
| `address.zipCode` | sim | 8 chars |

**Response:** `id` (UUID), espelho dos dados + `address.*` vindos do persistido.

---

## API `/customers`

| Método | Caminho | Resposta típica |
|--------|---------|-------------------|
| POST | `/customers` | 201 sem body, com `Location: /customers/{id}` |
| PUT | `/customers/{id}` | 204 ou 404 |
| DELETE | `/customers/{id}` | 204 ou 404 |
| GET | `/customers/{id}` | 200 ou 404 |
| GET | `/customers` | 200 com lista ou **204** se vazia |

---

## Erros HTTP

| Situação | Status |
|----------|--------|
| Bean Validation no body | **400** `ProblemDetail` |
| `BusinessRuleException` (CPF, CEP, nome, endereço inexistente) | **400** `ProblemDetail` |
| `NotFoundException` (cliente não existe em GET/PUT/DELETE) | **404** `ProblemDetail` |
| `UnavailableException` (ViaCEP e BrasilAPI fora do ar) | **503** `ProblemDetail` |
| Outras exceções | **500** |

Todo o mapeamento exceção → status fica em `adapters.in.rest.RestExceptionHandler`; o núcleo não conhece HTTP.

---

## Persistência (resumo)

Entidade `CustomerEntity` com o endereço em `@Embedded AddressEmbeddable` (colunas na própria tabela); `id` atribuído pelo domínio; DDL gerado, `create-drop`. Detalhes, riscos e scripts SQL: [04-modelo-dados.md](04-modelo-dados.md).

---

## Consulta de CEP (ViaCEP + fallback BrasilAPI v1)

Ordem e contratos (detalhes e critérios de fallback: [adr/0001-viacep-e-alternativas-consulta-cep.md](adr/0001-viacep-e-alternativas-consulta-cep.md)):

| Ordem | Cliente Feign | URL / path |
|-------|---------------|------------|
| 1ª | `ViaCepRestClient` | `https://viacep.com.br/ws/{zipCode}/json` |
| 2ª (só falha técnica na 1ª) | `BrasilApiCepRestClient` | `{brasilapi.cep.base-url}/api/cep/v1/{cep}` — padrão `https://brasilapi.com.br` |

- **`AddressLocatorAdapter`** implementa `AddressLocatorPort`: tenta ViaCEP; se resposta de negócio (`erro: true` ou sem CEP útil), lança `AddressNotFoundException` **sem** chamar BrasilAPI; se `FeignException` / rede indicar falha técnica (ex.: 5xx, 429, 403, sem status), tenta BrasilAPI v1; se a BrasilAPI também falhar tecnicamente, lança `AddressLocatorUnavailableException` (503). A normalização do CEP (só dígitos) é feita pelo `Address`.
- **Observabilidade:** logs em nível DEBUG com `cep_provider=viacep|brasilapi` (sem dados pessoais).
- **Timeouts Feign:** `application.properties` — `findAddressByZipCode` (ViaCEP) e `brasilApiCep` (`connect-timeout` / `read-timeout`).

---

## Configuração útil

- `CustomerConfig`: bean `CustomerServicePort` (o núcleo não tem anotações Spring).
- H2 console: `/h2`
- `spring.jpa.show-sql=true` (dev)

---

## Testes

- `CustomerTest` — regras do domínio, sem mock  
- `MappersTest` — ida e volta dos mappers MapStruct  
- `CustomerServiceTest` — unitário, portas mockadas  
- `ArchitectureTest` — ArchUnit, regra de dependência do hexágono  
- `AddressLocatorAdapterTest` — unitário, ViaCEP + BrasilAPI mockados (fallback e não-fallback)  
- `PocHexagonalApplicationTests` — contexto Spring  

---

## URLs locais (porta 8080)

| Recurso | URL |
|---------|-----|
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| H2 Console | http://localhost:8080/h2 |

OpenAPI metadata: `SpringDocConfig` (título “Hexangonal POC API”, contato ClickBus).

---

## Execução

```bash
mvn spring-boot:run
```

Java **21** alinhado ao `pom.xml`. Credenciais H2 em `application.properties`. Build: `mvn clean verify`.

---

[← Índice](README.md) · [01 Visão geral](01-visao-geral.md) · [03 Papéis](03-papeis.md)
