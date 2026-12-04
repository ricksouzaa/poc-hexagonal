# 05 — Revisão multidisciplinar

Uso: **retrospectiva**, **onboarding de time** ou **orquestração** de achados. Não duplica o detalhe por papel — isso está em [03-papeis.md](03-papeis.md).

---

## Síntese

O `poc-hexagonal` expõe **CRUD de clientes** com **ViaCEP** e **arquitetura hexagonal** (núcleo com portas, adaptadores na borda). É **POC / estudo**: não há auth, persistência durável na config padrão, nem endurecimento operacional completo.

---

## Arquitetura (hexágono)

```mermaid
flowchart LR
  subgraph driving
    REST[CustomerResource]
  end
  subgraph core
    subgraph application
      SVC[CustomerService]
      P_IN[CustomerServicePort]
      P_DB[(CustomerPersistencePort)]
      P_CEP[(AddressLocatorPort)]
    end
    subgraph domains
      MODEL[Customer + CustomerValidator]
    end
  end
  subgraph driven
    JPA[CustomerPersistenceAdapter]
    CEP[AddressLocatorAdapter]
    FEIGN[ViaCepRestClient]
    BR[BrasilApiCepRestClient]
  end
  REST --> P_IN
  P_IN --> SVC
  SVC --> MODEL
  SVC --> P_DB
  SVC --> P_CEP
  P_DB --> JPA
  P_CEP --> CEP --> FEIGN
  CEP -. fallback .-> BR
```

---

## Tensões (decisão pendente)

| Tensão | Direção sugerida |
|--------|------------------|
| Regra de negócio violada (CPF, CEP inexistente) → hoje **400** | Avaliar **422** ou contrato explícito com clientes |
| Lista vazia → **204** vs **200** + `[]` | Padronizar com consumidores |
| ViaCEP indisponível | Já há fallback para a BrasilAPI e **503** se as duas falharem; falta retry limitado ou cache |
| Mensagens de exceção / i18n | Completar `messages*.properties` |
| Schema vs app (NULL, UNIQUE CPF) | Ver [04-modelo-dados.md](04-modelo-dados.md) |

---

## Próximos passos sugeridos

1. Manter [02-referencia-tecnica.md](02-referencia-tecnica.md) alinhado a mudanças de API ou modelo.
2. Opcional: `docs/adr/` para decisões transversais.
3. Opcional: testes de integração; perfil `prod` (datasource externo, sem `show-sql`).
4. ~~CI com **Java 21** e `mvn verify`~~ — feito (`.github/workflows/build.yml`).

---

[← Índice](README.md) · [03 Papéis](03-papeis.md)
