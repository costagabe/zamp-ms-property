# ms-property — Microsserviço de Gestão de Imóveis

## 1. Objetivo

Gerenciar todo o ciclo de vida dos imóveis: cadastro, endereços, fotos, agendamento de visitas, avaliações e vistorias (entrega de chaves).

---

## 2. Responsabilidades

- CRUD de imóveis (Buildings)
- Gestão de endereços vinculados a imóveis
- Upload e associação de fotos dos imóveis
- Agendamento e gestão de visitas
- Avaliação de imóveis (laudos de valor)
- Vistoria de entrada e saída (entrega de chaves)
- Associação de imóveis a empresas (multi-tenant)

---

## 3. Entidades de Domínio

### 3.1 Building (Imóvel)
| Campo            | Tipo           | Descrição                          |
|------------------|----------------|------------------------------------|
| id               | UUID           | Identificador único                |
| companyId        | UUID           | Empresa dona do cadastro           |
| ownerId          | UUID           | ID do cliente proprietário (ref ms-client) |
| capitationDate   | LocalDate      | Data de captação do imóvel         |
| addressId        | UUID           | Endereço do imóvel                 |
| status           | Enum           | AVAILABLE, RENTED, MAINTENANCE, INACTIVE |
| propertyType     | Enum           | HOUSE, APARTMENT, COMMERCIAL, LAND, FARM |
| area             | Float          | Área em m²                         |
| bedrooms         | Integer        | Número de quartos                  |
| bathrooms        | Integer        | Número de banheiros                |
| parkingSpaces    | Integer        | Vagas de garagem                   |
| description      | Text           | Descrição detalhada                |
| rentValue        | BigDecimal     | Valor sugerido de aluguel          |
| saleValue        | BigDecimal     | Valor sugerido de venda            |
| condominiumFee   | BigDecimal     | Valor do condomínio                |
| iptuValue        | BigDecimal     | Valor do IPTU                      |
| photos           | Set\<Photo\>   | Fotos do imóvel                    |

### 3.2 Address (Endereço)
| Campo        | Tipo    | Descrição          |
|--------------|---------|---------------------|
| id           | UUID    | Identificador único |
| street       | String  | Rua/Logradouro     |
| neighbourhood| String  | Bairro              |
| city         | String  | Cidade              |
| state        | String  | Estado (UF)         |
| cep          | String  | CEP                 |
| number       | String  | Número              |
| complement   | String  | Complemento         |
| latitude     | Double  | Latitude (geocoding)|
| longitude    | Double  | Longitude (geocoding)|

### 3.3 Photo (Foto do Imóvel)
| Campo       | Tipo    | Descrição                                          |
|-------------|---------|-----------------------------------------------------|
| id          | UUID    | Identificador único                                |
| buildingId  | UUID    | Imóvel associado                                   |
| contentType | String  | Tipo do arquivo                                    |
| size        | Long    | Tamanho em bytes                                   |
| publicPath  | String  | URL pública (Supabase Storage)                     |
| storagePath | String  | Caminho no Supabase Storage (bucket/path)          |
| bucket      | String  | Nome do bucket no Supabase Storage                 |
| filename    | String  | Nome do arquivo                                    |
| extension   | String  | Extensão                                           |
| orderIndex  | Integer | Ordem de exibição                                  |
| isMain      | Boolean | Foto principal?                                    |

> **Nota:** O upload de fotos é feito diretamente pelo frontend via Supabase Storage. O ms-property recebe apenas os metadados (storagePath, storageUrl, etc.).

### 3.4 Visit (Visita) — **NOVO**
| Campo         | Tipo           | Descrição                        |
|---------------|----------------|----------------------------------|
| id            | UUID           | Identificador único              |
| buildingId    | UUID           | Imóvel visitado                  |
| clientId      | UUID           | Cliente visitante (ref ms-client)|
| brokerId      | UUID           | Corretor responsável (ref ms-client)|
| scheduledAt   | LocalDateTime  | Data/hora agendada               |
| status        | Enum           | SCHEDULED, CONFIRMED, DONE, CANCELLED, NO_SHOW |
| notes         | Text           | Observações                      |
| feedback      | Text           | Feedback pós-visita              |
| rating        | Integer        | Avaliação (1-5)                  |

### 3.5 PropertyValuation (Avaliação de Imóvel) — **NOVO**
| Campo          | Tipo        | Descrição                    |
|----------------|-------------|------------------------------|
| id             | UUID        | Identificador único          |
| buildingId     | UUID        | Imóvel avaliado              |
| evaluatorName  | String      | Nome do avaliador            |
| evaluationDate | LocalDate   | Data da avaliação            |
| estimatedValue | BigDecimal  | Valor estimado               |
| methodology    | String      | Metodologia utilizada        |
| notes          | Text        | Observações técnicas         |

### 3.6 KeyHandover (Vistoria / Entrega de Chaves) — **NOVO**
| Campo          | Tipo           | Descrição                       |
|----------------|----------------|---------------------------------|
| id             | UUID           | Identificador único             |
| buildingId     | UUID           | Imóvel                          |
| contractId     | UUID           | Contrato associado (ref ms-contract) |
| type           | Enum           | CHECK_IN, CHECK_OUT             |
| inspectionDate | LocalDate      | Data da vistoria                |
| status         | Enum           | PENDING, IN_PROGRESS, COMPLETED, DISPUTED |
| checklist      | JSON           | Itens verificados com status    |
| observations   | Text           | Observações gerais              |
| photos         | Set\<Photo\>   | Fotos da vistoria               |
| signedByTenant | Boolean        | Assinado pelo inquilino?        |
| signedByOwner  | Boolean        | Assinado pelo proprietário?     |

---

## 4. API Endpoints

### 4.1 Imóveis
| Método | Endpoint                    | Descrição                    | Permissão          |
|--------|-----------------------------|------------------------------|--------------------|
| POST   | `/buildings`                | Criar imóvel                 | CREATE_BUILDINGS   |
| PUT    | `/buildings/{id}`           | Atualizar imóvel             | UPDATE_BUILDINGS   |
| GET    | `/buildings/{id}`           | Buscar por ID                | READ_BUILDINGS     |
| GET    | `/buildings`                | Listar com filtros/paginação | READ_ALL_BUILDINGS |
| DELETE | `/buildings/{id}`           | Remover imóvel               | DELETE_BUILDINGS   |

### 4.2 Endereços
| Método | Endpoint                    | Descrição                    | Permissão            |
|--------|-----------------------------|------------------------------|----------------------|
| POST   | `/addresses`                | Criar endereço               | CREATE_ADDRESSES     |
| PUT    | `/addresses/{id}`           | Atualizar endereço           | UPDATE_ADDRESSES     |
| GET    | `/addresses/{id}`           | Buscar por ID                | READ_ADDRESSES       |
| GET    | `/addresses`                | Listar com filtros/paginação | READ_ALL_ADDRESSES   |
| DELETE | `/addresses/{id}`           | Remover endereço             | DELETE_ADDRESSES     |

### 4.3 Fotos do Imóvel
> Upload de fotos é feito pelo frontend via Supabase Storage. O backend recebe apenas metadados.

| Método | Endpoint                              | Descrição                                              | Permissão              |
|--------|---------------------------------------|--------------------------------------------------------|------------------------|
| POST   | `/buildings/{buildingId}/photos`      | Registrar metadados de foto (upload via Supabase Storage) | UPDATE_BUILDINGS    |
| GET    | `/buildings/{buildingId}/photos`      | Listar fotos (retorna metadados com URLs do Supabase)  | READ_BUILDINGS         |
| DELETE | `/buildings/{buildingId}/photos/{id}` | Remover metadados de foto (remoção do storage pelo frontend) | UPDATE_BUILDINGS |
| PUT    | `/buildings/{buildingId}/photos/{id}/main` | Definir como principal | UPDATE_BUILDINGS  |

### 4.4 Visitas — **NOVO**
| Método | Endpoint                              | Descrição              | Permissão              |
|--------|---------------------------------------|------------------------|------------------------|
| POST   | `/visits`                             | Agendar visita         | CREATE_BUILDINGS       |
| PUT    | `/visits/{id}`                        | Atualizar visita       | UPDATE_BUILDINGS       |
| GET    | `/visits/{id}`                        | Buscar por ID          | READ_BUILDINGS         |
| GET    | `/visits`                             | Listar com filtros     | READ_ALL_BUILDINGS     |
| PATCH  | `/visits/{id}/status`                 | Alterar status         | UPDATE_BUILDINGS       |
| POST   | `/visits/{id}/feedback`               | Registrar feedback     | UPDATE_BUILDINGS       |

### 4.5 Avaliações — **NOVO**
| Método | Endpoint                                       | Descrição              |
|--------|------------------------------------------------|------------------------|
| POST   | `/buildings/{buildingId}/valuations`           | Criar avaliação        |
| GET    | `/buildings/{buildingId}/valuations`           | Listar avaliações      |
| GET    | `/buildings/{buildingId}/valuations/{id}`      | Buscar por ID          |

### 4.6 Vistorias — **NOVO**
| Método | Endpoint                                       | Descrição              |
|--------|------------------------------------------------|------------------------|
| POST   | `/key-handovers`                               | Criar vistoria         |
| PUT    | `/key-handovers/{id}`                          | Atualizar              |
| GET    | `/key-handovers/{id}`                          | Buscar por ID          |
| GET    | `/key-handovers`                               | Listar com filtros     |
| PATCH  | `/key-handovers/{id}/status`                   | Alterar status         |
| POST   | `/key-handovers/{id}/photos`                   | Upload de fotos        |

---

## 5. Regras de Negócio

1. **Captação**: Todo imóvel deve ter data de captação e um proprietário (ownerId) associado
2. **Endereço obrigatório**: Imóvel não pode ser criado sem endereço
3. **Fotos**: Máximo de 30 fotos por imóvel. Apenas uma pode ser "principal"
4. **Visita**: Não permitir agendar visita para imóvel com status INACTIVE
5. **Visita conflito**: Verificar se não há visita agendada no mesmo horário (intervalo de 1h)
6. **Vistoria**: Vistoria de CHECK_OUT só pode ser criada se existir CHECK_IN anterior para o mesmo contrato
7. **Vistoria disputa**: Se houver divergência, status muda para DISPUTED e notifica as partes
8. **Status do imóvel**: Atualizar automaticamente quando contrato é criado (RENTED) ou encerrado (AVAILABLE)
9. **Filtros**: Permitir busca por cidade, bairro, tipo, faixa de valor, área, quartos
10. **Geocoding**: Ao cadastrar endereço, tentar obter latitude/longitude automaticamente

---

## 6. Eventos Produzidos

| Evento                  | Exchange/Queue                  | Payload                                    |
|-------------------------|--------------------------------|---------------------------------------------|
| `BuildingCreated`       | `property.building.created`    | `{ buildingId, ownerId, companyId }`       |
| `BuildingUpdated`       | `property.building.updated`    | `{ buildingId, status, companyId }`        |
| `BuildingStatusChanged` | `property.building.status`     | `{ buildingId, oldStatus, newStatus }`     |
| `VisitScheduled`        | `property.visit.scheduled`     | `{ visitId, buildingId, clientId, scheduledAt }` |
| `VisitCompleted`        | `property.visit.completed`     | `{ visitId, buildingId, feedback, rating }`|
| `KeyHandoverCompleted`  | `property.handover.completed`  | `{ handoverId, buildingId, contractId, type }` |

---

## 7. Eventos Consumidos

| Evento              | Origem       | Ação                                             |
|---------------------|-------------|--------------------------------------------------|
| `ContractCreated`   | ms-contract | Atualizar status do imóvel para RENTED            |
| `ContractTerminated`| ms-contract | Atualizar status do imóvel para AVAILABLE         |
| `ClientDeleted`     | ms-client   | Desassociar cliente dos imóveis                   |

---

## 8. Schema do Banco de Dados

```sql
-- Schema: property_service (no Supabase PostgreSQL)

CREATE SCHEMA IF NOT EXISTS property_service;
SET search_path TO property_service;

CREATE TABLE address (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    street VARCHAR(255),
    neighbourhood VARCHAR(255),
    city VARCHAR(255),
    state VARCHAR(2),
    cep VARCHAR(9),
    number VARCHAR(20),
    complement VARCHAR(255),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    company_id UUID NOT NULL,
    created_by UUID,
    updated_by UUID,
    deleted_by UUID,
    created_at TIMESTAMP DEFAULT NOW(),
    last_updated_at TIMESTAMP,
    version INT DEFAULT 1,
    is_deleted BOOLEAN DEFAULT FALSE
);

CREATE TABLE building (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    owner_id UUID,
    capitation_date DATE,
    address_id UUID REFERENCES address(id),
    status VARCHAR(30) DEFAULT 'AVAILABLE',
    property_type VARCHAR(30),
    area FLOAT,
    bedrooms INT,
    bathrooms INT,
    parking_spaces INT,
    description TEXT,
    rent_value NUMERIC(12,2),
    sale_value NUMERIC(12,2),
    condominium_fee NUMERIC(12,2),
    iptu_value NUMERIC(12,2),
    created_by UUID,
    updated_by UUID,
    deleted_by UUID,
    created_at TIMESTAMP DEFAULT NOW(),
    last_updated_at TIMESTAMP,
    version INT DEFAULT 1,
    is_deleted BOOLEAN DEFAULT FALSE
);

CREATE TABLE photo (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    building_id UUID NOT NULL REFERENCES building(id),
    content_type VARCHAR(100),
    size BIGINT,
    public_path VARCHAR(500),
    storage_path VARCHAR(500),
    bucket VARCHAR(100) DEFAULT 'property-photos',
    filename VARCHAR(255),
    extension VARCHAR(10),
    order_index INT DEFAULT 0,
    is_main BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT NOW(),
    is_deleted BOOLEAN DEFAULT FALSE
);

CREATE TABLE visit (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    building_id UUID NOT NULL REFERENCES building(id),
    client_id UUID NOT NULL,
    broker_id UUID,
    company_id UUID NOT NULL,
    scheduled_at TIMESTAMP NOT NULL,
    status VARCHAR(30) DEFAULT 'SCHEDULED',
    notes TEXT,
    feedback TEXT,
    rating INT,
    created_by UUID,
    created_at TIMESTAMP DEFAULT NOW(),
    last_updated_at TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE
);

CREATE TABLE property_valuation (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    building_id UUID NOT NULL REFERENCES building(id),
    evaluator_name VARCHAR(255),
    evaluation_date DATE,
    estimated_value NUMERIC(14,2),
    methodology VARCHAR(255),
    notes TEXT,
    company_id UUID NOT NULL,
    created_at TIMESTAMP DEFAULT NOW(),
    is_deleted BOOLEAN DEFAULT FALSE
);

CREATE TABLE key_handover (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    building_id UUID NOT NULL REFERENCES building(id),
    contract_id UUID,
    type VARCHAR(20) NOT NULL,
    inspection_date DATE,
    status VARCHAR(30) DEFAULT 'PENDING',
    checklist JSONB,
    observations TEXT,
    signed_by_tenant BOOLEAN DEFAULT FALSE,
    signed_by_owner BOOLEAN DEFAULT FALSE,
    company_id UUID NOT NULL,
    created_by UUID,
    created_at TIMESTAMP DEFAULT NOW(),
    last_updated_at TIMESTAMP,
    is_deleted BOOLEAN DEFAULT FALSE
);

CREATE TABLE key_handover_photos (
    key_handover_id UUID REFERENCES key_handover(id),
    photo_id UUID REFERENCES photo(id),
    PRIMARY KEY (key_handover_id, photo_id)
);
```

---

## 9. Dependências de Outros Serviços

| Serviço      | Tipo     | Descrição                                    |
|-------------|----------|-----------------------------------------------|
| ms-auth     | Sync     | Validação de JWT (via Supabase JWKS), dados de empresa |
| ms-client   | Sync     | Buscar dados do proprietário e visitantes      |
| ms-contract | Async    | Receber eventos de criação/encerramento de contrato |

> **Nota:** Fotos são armazenadas no Supabase Storage (upload pelo frontend). O ms-property gerencia apenas os metadados.

---

## 10. Configuração

```properties
# application.properties (Quarkus)

quarkus.application.name=ms-property
quarkus.http.port=8082
quarkus.http.root-path=/property

# Datasource (Supabase PostgreSQL)
quarkus.datasource.db-kind=postgresql
quarkus.datasource.jdbc.url=jdbc:postgresql://db.${SUPABASE_PROJECT_REF}.supabase.co:5432/postgres?currentSchema=property_service
quarkus.datasource.username=postgres
quarkus.datasource.password=${SUPABASE_DB_PASSWORD}
quarkus.hibernate-orm.database.generation=update
quarkus.hibernate-orm.database.default-schema=property_service

# JWT — Validação via JWKS do Supabase
mp.jwt.verify.publickey.location=https://${SUPABASE_PROJECT_REF}.supabase.co/.well-known/jwks.json
mp.jwt.verify.issuer=https://${SUPABASE_PROJECT_REF}.supabase.co/auth/v1

# RabbitMQ (SmallRye Reactive Messaging)
mp.messaging.outgoing.building-created.connector=smallrye-rabbitmq
mp.messaging.outgoing.building-created.exchange.name=property.building.created
mp.messaging.incoming.contract-created.connector=smallrye-rabbitmq
mp.messaging.incoming.contract-created.queue.name=property.contract.created

rabbitmq-host=localhost
rabbitmq-port=5672
rabbitmq-username=admin
rabbitmq-password=admin

# REST Client (SmallRye Stork + Microprofile REST Client)
quarkus.rest-client.ms-client-api.url=stork://ms-client
quarkus.rest-client.ms-document-api.url=stork://ms-document

# Service Discovery
quarkus.stork.ms-client.service-discovery.type=consul
quarkus.stork.ms-document.service-discovery.type=consul
```

