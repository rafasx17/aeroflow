# ✈️ Aeroflow — Flight Management API

<p align="left">
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white"/>
  <img src="https://img.shields.io/badge/Spring_Boot-4.0.5-6DB33F?style=for-the-badge&logo=spring&logoColor=white"/>
  <img src="https://img.shields.io/badge/H2-Database-blue?style=for-the-badge"/>
  <img src="https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white"/>
  <img src="https://img.shields.io/badge/Status-Concluído-brightgreen?style=for-the-badge"/>
</p>

API REST para gerenciamento de operações aeroportuárias. Controla o ciclo de vida completo de um voo — do cadastro até a decolagem — com uma **máquina de estados** que valida e impede transições inválidas, gerenciamento de portões com controle de disponibilidade e operações de solo com liberação automática de gate.

---

## Stack e o porquê

| Tecnologia | Motivo |
|---|---|
| **Java 17** | LTS com records, pattern matching e performance melhorada — padrão de mercado para projetos novos |
| **Spring Boot 4** | Autoconfiguration, injeção de dependência e ecossistema robusto — sem overhead de configuração manual |
| **Spring Data JPA** | Repositórios com zero boilerplate — queries automáticas por convenção de nome |
| **H2 (in-memory)** | Banco embutido — roda sem instalar nada externamente, ideal para dev e testes |
| **Lombok** | Elimina getters, setters, builders e construtores repetitivos mantendo código limpo |
| **Bean Validation** | Validação declarativa via anotações — erros capturados antes de chegar na service layer |

---

## Funcionalidades

- **Gestão de Voos** — cadastro com número, companhia aérea, origem, destino e horário previsto
- **Gestão de Portões** — status `LIVRE` / `OCUPADO` / `EM_MANUTENCAO` com controle de disponibilidade
- **Operações de Solo** — vincula voo a portão e gerencia o ciclo de vida completo
- **Máquina de estados** — transições de status validadas, erros descritivos para transições inválidas
- **Liberação automática de portão** — ao atingir `PRONTO_PARA_DECOLAGEM`, o gate é liberado automaticamente
- **Tratamento centralizado de erros** — `GlobalExceptionHandler` com responses padronizadas em JSON

---

## Máquina de Estados

O coração do projeto. Cada voo passa por 5 etapas obrigatórias e em ordem. Nenhuma etapa pode ser pulada.

```
  [CHECK_IN_ABERTO]
         │
         ▼
  [EMBARQUE_FINALIZADO]
         │
         ▼
  [PISTA_EM_ATENDIMENTO]
         │
         ▼
  [LIBERADO_COI]
         │
         ▼
  [PRONTO_PARA_DECOLAGEM] ──► portão liberado automaticamente
```

Tentativa de pular etapas retorna `400 Bad Request` com mensagem clara:

```json
{
  "status": 400,
  "message": "Operação negada: O voo precisa passar por PISTA_EM_ATENDIMENTO antes da liberação do COI.",
  "timestamp": "2026-05-25T14:00:00"
}
```

---

## Endpoints

### ✈️ Voos — `/api/voos`

| Método | Rota | Descrição |
|--------|------|-----------|
| `POST` | `/api/voos` | Cadastrar voo |
| `GET` | `/api/voos` | Listar todos os voos |
| `GET` | `/api/voos/{id}` | Buscar voo por ID |
| `DELETE` | `/api/voos/{id}` | Deletar voo |

**Exemplo — Criar voo:**
```json
POST /api/voos
{
  "flightNumber": "LA3042",
  "airline": "LATAM",
  "origin": "GRU",
  "destination": "CGH",
  "scheduledTime": "2026-05-25T14:30:00"
}
```

---

### 🚪 Portões — `/api/portoes`

| Método | Rota | Descrição |
|--------|------|-----------|
| `POST` | `/api/portoes?gateNumber=A1` | Cadastrar portão |
| `GET` | `/api/portoes` | Listar todos os portões |
| `GET` | `/api/portoes/livres` | Listar portões disponíveis |
| `GET` | `/api/portoes/{id}` | Buscar portão por ID |
| `PUT` | `/api/portoes/{id}/status?novoStatus=EM_MANUTENCAO` | Atualizar status |

---

### 🛠️ Operações de Solo — `/api/operacoes`

| Método | Rota | Descrição |
|--------|------|-----------|
| `POST` | `/api/operacoes/iniciar?flightId=1&gateId=2` | Iniciar operação (aloca voo ao portão) |
| `GET` | `/api/operacoes` | Listar todas as operações |
| `GET` | `/api/operacoes/{id}` | Buscar operação por ID |
| `PUT` | `/api/operacoes/{id}/status` | Avançar status (máquina de estados) |

**Exemplo — Avançar status:**
```json
PUT /api/operacoes/1/status
{
  "newStatus": "EMBARQUE_FINALIZADO",
  "observations": "Embarque concluído sem intercorrências"
}
```

---

## Como rodar

**Pré-requisitos:** Java 17+

```bash
# Clonar o repositório
git clone https://github.com/rafasx17/aeroflow.git
cd aeroflow

# Rodar a aplicação
./mvnw spring-boot:run
```

- API: `http://localhost:8080`
- Console H2 (banco em memória): `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:testdb`
  - User: `sa` | Password: *(em branco)*

---

## Arquitetura

```
src/main/java/com/rafaelseco/aeroflow/
├── controller/         # Camada HTTP — recebe requests e retorna responses
├── service/            # Regras de negócio e máquina de estados
├── repository/         # Acesso ao banco via Spring Data JPA
├── model/              # Entidades JPA
│   └── enums/          # FlightStatus (com lógica de transição), GateStatus
├── dto/                # Request e Response DTOs — desacopla entidades da API
└── exception/          # BusinessException + GlobalExceptionHandler
```

A separação em camadas garante que regras de negócio ficam na `service`, a `controller` apenas delega, e erros são tratados de forma centralizada sem `try/catch` espalhados pelo código.
