# 04 — Modelo de dados (DBA) e DDL

Análise do **modelo físico** das entidades JPA, **riscos** (app vs schema) e scripts **`CREATE TABLE`**. Índice: [README.md](README.md). Visão de produto: [01-visao-geral.md](01-visao-geral.md).

---

## 1. Visão do modelo (lógico)

```mermaid
erDiagram
  CUSTOMER {
    string id PK "gerado pelo domínio (build do Customer)"
    string name
    date birthday
    string tax_id_number
    string zip_code
    string street
    string complement
    string district
    string city
    string state
  }
```

O endereço não tem identidade própria no domínio (é um record imutável) e é persistido como **`@Embedded`** (`AddressEmbeddable`): as colunas ficam na própria tabela `customer`, sem tabela `address`, sem FK e sem linhas órfãs a cada atualização. Até a refatoração do PR #2, era `@ManyToOne` com `CascadeType.ALL` para uma entidade `address` com `@Id` próprio.

---

## 2. Riscos e inconsistências

### 2.1 Cardinalidade vs semântica

Resolvido com `@Embedded`: endereço é 1:1 por construção.

### 2.2 Regras só na aplicação

| Regra na API / domínio | No banco? |
|------------------------|-----------|
| `name` obrigatório | Coluna pode ser NULL |
| CPF 11 caracteres | `length` 11; NULL usualmente permitido |
| CEP 8 caracteres | `length` 8; nullable típico |
| Unicidade CPF | Sem `UNIQUE` |

### 2.4 Outros

- `varchar(255)` em logradouro/cidade — casos longos podem estourar.
- Sem índice de negócio (CPF, CEP) além de PK/FK.
- `id` atribuído pelo domínio: o `save` do Spring Data faz `merge` (um SELECT antes do INSERT). Aceitável na POC; implementar `Persistable` evita o SELECT.
- **H2 + `create-drop`:** sem Flyway/Liquibase; schema só nas entidades.

---

## 3. DDL — H2 (fiel ao código atual)

```sql
-- POC hexagonal — H2 (CustomerEntity + AddressEmbeddable)

DROP TABLE IF EXISTS customer;

CREATE TABLE customer (
  id             VARCHAR(255) NOT NULL,
  name           VARCHAR(255),
  birthday       DATE,
  tax_id_number  VARCHAR(11),
  zip_code       VARCHAR(8),
  street         VARCHAR(255),
  complement     VARCHAR(255),
  district       VARCHAR(255),
  city           VARCHAR(255),
  state          VARCHAR(2),
  CONSTRAINT pk_customer PRIMARY KEY (id)
);

-- Opcional (não aplicado pelo código atual):
-- CREATE UNIQUE INDEX uq_customer_tax_id ON customer (tax_id_number);
```

---

## 4. DDL endurecido (referência de evolução)

Não corresponde ao JPA atual sem mudar entidades e migrações:

```sql
CREATE TABLE customer (
  id             VARCHAR(36)  NOT NULL,
  name           VARCHAR(255) NOT NULL,
  birthday       DATE,
  tax_id_number  CHAR(11)     NOT NULL,
  zip_code       CHAR(8)      NOT NULL,
  street         VARCHAR(255) NOT NULL,
  complement     VARCHAR(255),
  district       VARCHAR(255) NOT NULL,
  city           VARCHAR(255) NOT NULL,
  state          CHAR(2)      NOT NULL,
  CONSTRAINT pk_customer PRIMARY KEY (id),
  CONSTRAINT uq_customer_tax_id UNIQUE (tax_id_number)
);

CREATE INDEX idx_customer_zip_code ON customer (zip_code);
```

---

## 5. Checklist

- [ ] CPF único no banco?
- [ ] Política de exclusão (órfãos)?
- [ ] SGBD alvo + ferramenta de migração?
- [ ] Tamanhos de coluna suficientes?

---

*Fonte: `adapters/out/persistence/customer/entities/`, `application.properties`.*

[← Índice](README.md)
