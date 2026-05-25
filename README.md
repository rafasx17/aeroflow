# ✈️ Aeroflow — Flight Management API

API REST para gerenciamento de operações aeroportuárias, construída com Java 17 e Spring Boot 4. Controla voos, portões e operações de solo com uma máquina de estados que impede transições inválidas.

## Stack e o porquê

- **Java 17 + Spring Boot 4** — LTS com suporte nativo a records, pattern matching e maturidade para produção
- **Spring Data JPA + H2** — persistência com zero configuração; banco em memória facilita rodar sem dependências externas
- **Lombok** — elimina boilerplate (getters, setters, builders, construtores) sem perder legibilidade
- **Bean Validation (Jakarta)** — validação declarativa via anotações, erros padronizados antes de chegar na service layer
- **GlobalExceptionHandler** — centraliza tratamento de erros com responses consistentes em JSON

## O que foi construído

- **CRUD de Voos** — cadastro com número, companhia, origem, destino e horário previsto
- **Gestão de Portões** — status LIVRE / OCUPADO / EM_MANUTENCAO com controle automático de disponibilidade
- **Operações de Solo** — vincula voo a portão e gerencia o ciclo de vida completo com máquina de estados
- **Máquina de estados com validação de transições** — impede pular etapas do fluxo operacional
- **Liberação automática de portão** — ao atingir `PRONTO_PARA_DECOLAGEM`, o portão é liberado automaticamente

## Fluxo de Status do Voo

```
CHECK_IN_ABERTO
      ↓
EMBARQUE_FINALIZADO
      ↓
PISTA_EM_ATENDIMENTO
      ↓
LIBERADO_COI
      ↓
PRONTO_PARA_DECOLAGEM  →  portão liberado automaticamente
```

Qualquer tentativa de pular etapas retorna erro 400 com mensagem descritiva. Exemplo:
```json
{
  "status": 400,
  "message": "Operação negada: O voo precisa passar por PISTA_EM_ATENDIMENTO antes da liberação do COI.",
  "timestamp": "2026-05-25T10:00:00"
}
```

## Endpoints

### Voos — `/api/voos`
| Método | Rota | Descrição |
|--------|------|-----------|
| POST | `/api/voos` | Cadastrar voo |
| GET | `/api/voos` | Listar todos os voos |
| GET | `/api/voos/{id}` | Buscar voo por ID |
| DELETE | `/api/voos/{id}` | Deletar voo |

### Portões — `/api/portoes`
| Método | Rota | Descrição |
|--------|------|-----------|
| POST | `/api/portoes?gateNumber=A1` | Cadastrar portão |
| GET | `/api/portoes` | Listar todos os portões |
| GET | `/api/portoes/livres` | Listar portões disponíveis |
| GET | `/api/portoes/{id}` | Buscar portão por ID |
| PUT | `/api/portoes/{id}/status?novoStatus=EM_MANUTENCAO` | Atualizar status do portão |

### Operações de Solo — `/api/operacoes`
| Método | Rota | Descrição |
|--------|------|-----------|
| POST | `/api/operacoes/iniciar?flightId=1&gateId=2` | Iniciar operação (aloca voo ao portão) |
| GET | `/api/operacoes` | Listar todas as operações |
| GET | `/api/operacoes/{id}` | Buscar operação por ID |
| PUT | `/api/operacoes/{id}/status` | Avançar status (máquina de estados) |

### Exemplo de request — Criar Voo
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

### Exemplo de request — Avançar Status
```json
PUT /api/operacoes/1/status
{
  "newStatus": "EMBARQUE_FINALIZADO",
  "observations": "Embarque concluído sem intercorrências"
}
```

## Como rodar

**Pré-requisitos:** Java 17+, Maven (ou usar o wrapper incluso)

```bash
# Clonar o repositório
git clone https://github.com/rafasx17/aeroflow.git
cd aeroflow

# Rodar a aplicação
./mvnw spring-boot:run
```

API disponível em `http://localhost:8080`

Console H2 (banco em memória): `http://localhost:8080/h2-console`

## Estrutura do projeto

```
src/main/java/com/rafaelseco/aeroflow/
├── controller/       # Camada HTTP — recebe requests, retorna responses
├── service/          # Regras de negócio e máquina de estados
├── repository/       # Acesso ao banco via Spring Data JPA
├── model/            # Entidades JPA (Flight, Gate, GroundOperation)
│   └── enums/        # FlightStatus (com lógica de transição), GateStatus
├── dto/              # Request e Response DTOs
└── exception/        # BusinessException + GlobalExceptionHandler
```

## Tecnologias

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0.5-6DB33F?style=flat&logo=spring&logoColor=white)
![H2](https://img.shields.io/badge/H2-Database-blue?style=flat)
![Maven](https://img.shields.io/badge/Maven-Build-C71A36?style=flat&logo=apache-maven&logoColor=white)
