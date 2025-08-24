# Sistema de Agendamento de Transferências Financeiras - Backend

Sistema backend desenvolvido em **Spring Boot** para agendamento de transferências financeiras com cálculo automático de taxas baseado em regras de negócio específicas.
Desenvolvido exclusivamente como desafio técnico para a GlobalTI.

## Tecnologias Utilizadas

- **Java 11** - Linguagem de programação
- **Spring Boot 2.7.18** - Framework para aplicações Java
- **Spring Data JPA** - Persistência de dados
- **H2 Database** - Banco de dados em memória
- **Maven** - Gerenciador de dependências
- **Lombok** - Redução de boilerplate code


## Arquitetura do Sistema

### Padrões Arquiteturais
- **Arquitetura em Camadas** (Controller → Service → Repository)
- **DTO Pattern** para transferência de dados
- **Repository Pattern** para acesso a dados
- **Service Layer** para lógica de negócio
- **Global Exception Handler** para tratamento de erros

### Estrutura do Projeto
```
src/
├── main/
│   ├── java/com/globalti/transferencia/
│   │   ├── controller/          # Controllers REST
│   │   ├── service/             # Lógica de negócio
│   │   ├── repository/          # Acesso a dados
│   │   ├── entity/              # Entidades JPA
│   │   ├── dto/                 # Data Transfer Objects
│   │   └── config/              # Configurações
│   └── resources/
│       ├── application.properties    # Configurações principais
│       ├── application-dev.properties # Configurações de desenvolvimento
│       ├── application-prod.properties # Configurações de produção
│       ├── application-test.properties # Configurações de teste
│       ├── schema.sql               # Schema do banco
│       ├── data.sql                 # Dados iniciais
│       └── logback-spring.xml       # Configuração de logs
└── test/                        # Testes unitários
```

## Regras de Cálculo de Taxas

O sistema implementa as seguintes regras de cálculo de taxas conforme especificação:

| Dias para Transferência | Taxa Fixa | Taxa Percentual | Exemplo (R$ 1000,00) |
|------------------------|------------|-----------------|----------------------|
| 0 dias                 | R$ 3,00    | 2,5%            | R$ 3,00 + R$ 25,00 = R$ 28,00 |
| 1-10 dias             | R$ 12,00   | 0,0%            | R$ 12,00 + R$ 0,00 = R$ 12,00 |
| 11-20 dias            | R$ 0,00    | 8,2%            | R$ 0,00 + R$ 82,00 = R$ 82,00 |
| 21-30 dias            | R$ 0,00    | 6,9%            | R$ 0,00 + R$ 69,00 = R$ 69,00 |
| 31-40 dias            | R$ 0,00    | 4,7%            | R$ 0,00 + R$ 47,00 = R$ 47,00 |
| 41-50 dias            | R$ 0,00    | 1,7%            | R$ 0,00 + R$ 17,00 = R$ 17,00 |
| Mais de 50 dias       | **Não aplicável** | **Erro** | **Transferência rejeitada** |

## API REST

### Endpoints Principais

#### 1. Agendar Transferência
```http
POST /api/transferencias
Content-Type: application/json

{
  "contaOrigem": "1234567890",
  "contaDestino": "0987654321",
  "valor": 1000.00,
  "dataTransferencia": "2024-02-15"
}
```

#### 2. Listar Todas as Transferências
```http
GET /api/transferencias
```

#### 3. Buscar Transferência por ID
```http
GET /api/transferencias/{id}
```

#### 4. Buscar por Conta de Origem
```http
GET /api/transferencias/origem/{contaOrigem}
```

#### 5. Buscar por Conta de Destino
```http
GET /api/transferencias/destino/{contaDestino}
```

#### 6. Buscar por Período
```http
GET /api/transferencias/periodo?dataInicio=2024-01-01&dataFim=2024-01-31
```

#### 7. Cancelar Transferência
```http
PUT /api/transferencias/{id}/cancelar
```

#### 8. Calcular Taxa (sem salvar)
```http
GET /api/transferencias/calcular-taxa?valor=1000.00&dataTransferencia=2024-02-15
```

#### 9. Health Check
```http
GET /api/transferencias/health
```

### Respostas da API

#### Sucesso (200/201)
```json
{
  "id": 1,
  "contaOrigem": "1234567890",
  "contaDestino": "0987654321",
  "valor": 1000.00,
  "taxa": 28.00,
  "valorTotal": 1028.00,
  "dataTransferencia": "2024-02-15",
  "dataAgendamento": "2024-01-15",
  "dataCriacao": "2024-01-15T10:30:00",
  "status": "AGENDADA",
  "diasParaTransferencia": 31
}
```

#### Erro de Validação (400)
```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Erro de Validação",
  "message": "Dados de entrada inválidos",
  "details": {
    "contaOrigem": "A conta de origem deve ter exatamente 10 dígitos",
    "valor": "O valor deve ser maior que zero"
  }
}
```

## Instalação e Execução

### Pré-requisitos
- **Java 11** ou superior
- **Maven 3.6** ou superior
- **Docker** (opcional, para containerização)

### 1. Clone o Repositório
```bash
git clone <url-do-repositorio>
cd transferencia-backend
```

### 2. Execução Local

#### Compilar o Projeto
```bash
mvn clean compile
```

#### Executar Testes
```bash
mvn test
```

#### Executar a Aplicação
```bash
mvn spring-boot:run
```

#### Criar JAR Executável
```bash
mvn clean package
java -jar target/transferencia-backend-1.0.0.jar
```



### 4. Execução com Makefile

#### Ver Comandos Disponíveis
```bash
make help
```

#### Executar em Desenvolvimento
```bash
make dev
```

#### Executar em Produção
```bash
make prod
```

#### Deploy Completo
```bash
make deploy
```

## Configurações de Ambiente

### Perfis Disponíveis

#### Desenvolvimento (dev)
- Logging detalhado
- Console H2 habilitado
- Dados de exemplo carregados automaticamente

#### Produção (prod)
- Logging otimizado
- Console H2 desabilitado
- Configurações de segurança

#### Teste (test)
- Banco de dados em memória para testes
- Logging reduzido

### Variáveis de Ambiente
```bash
# Perfil ativo
SPRING_PROFILES_ACTIVE=dev

# Configurações do servidor
SERVER_PORT=8080
SERVER_SERVLET_CONTEXT_PATH=/api

# Configurações do banco H2
SPRING_DATASOURCE_URL=jdbc:h2:mem:transferenciadb
SPRING_DATASOURCE_USERNAME=sa
SPRING_DATASOURCE_PASSWORD=password

# Configurações JPA
SPRING_JPA_HIBERNATE_DDL_AUTO=create-drop
SPRING_JPA_SHOW_SQL=true
```

## Banco de Dados

### H2 Database (Padrão)
- **URL**: `jdbc:h2:mem:transferenciadb`
- **Username**: `sa`
- **Password**: `password`
- **Console**: `http://localhost:8080/api/h2-console`

### Estrutura da Tabela
```sql
CREATE TABLE transferencias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    conta_origem VARCHAR(10) NOT NULL,
    conta_destino VARCHAR(10) NOT NULL,
    valor DECIMAL(12,2) NOT NULL,
    taxa DECIMAL(5,2) NOT NULL,
    data_transferencia DATE NOT NULL,
    data_agendamento DATE NOT NULL,
    data_criacao TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL
);
```

## Testes

### Executar Testes
```bash
# Todos os testes
mvn test

# Testes com cobertura
mvn test jacoco:report

# Testes específicos
mvn test -Dtest=CalculoTaxaServiceTest
```

### Cobertura de Testes
- **CalculoTaxaService**: 100% de cobertura
- **Validações de entrada**: Cobertas
- **Cenários de erro**: Testados
- **Regras de negócio**: Validadas

## Logs

### Configuração de Logs
- **Desenvolvimento**: Logs detalhados (DEBUG)
- **Produção**: Logs otimizados (INFO/WARN)
- **Arquivo**: `logs/application.log`

### Níveis de Log
- **DEBUG**: Detalhes de execução
- **INFO**: Informações gerais
- **WARN**: Avisos
- **ERROR**: Erros

## Deploy

### 1. Build da Aplicação
```bash
mvn clean package -DskipTests
```

### 2. Execução em Produção
```bash
java -jar -Dspring.profiles.active=prod target/transferencia-backend-1.0.0.jar
```

### 3. Verificação de Saúde
```bash
curl http://localhost:8080/api/transferencias/health
```

## Segurança

### Validações Implementadas
- **Contas**: Formato XXXXXXXXXX (10 dígitos)
- **Valores**: Positivos e com precisão decimal
- **Datas**: Validação de datas futuras
- **Taxas**: Cálculo automático baseado em regras

### Tratamento de Erros
- **Validação de entrada**: 400 Bad Request
- **Recurso não encontrado**: 404 Not Found
- **Estado inválido**: 409 Conflict
- **Erro interno**: 500 Internal Server Error

## Monitoramento

### Endpoints de Monitoramento
- **Health Check**: `/api/transferencias/health`
- **Status da aplicação**: Verificação automática

### Métricas Disponíveis
- **Logs estruturados**: Para análise
- **Tratamento de exceções**: Centralizado
- **Validações**: Com mensagens claras

## Licença

Este projeto está sob a licença MIT. Veja o arquivo [LICENSE](LICENSE) para mais detalhes.

## Autores

- **Erion Maia** - [erionmaia@gmail.com](mailto:erionmaia@gmail.com)

---

**Versão**: 1.0.0  
**Última Atualização**: Agosto 2025  
**Status**: ✅ Desenvolvimento
