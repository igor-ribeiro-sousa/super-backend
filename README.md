# Backend Spring - Guia Rapido

Este projeto e uma API REST em Java com Spring Boot, organizada em dois modulos Maven:

- `framework-api-restfull-crud`: framework base com componentes genericos (`GenericController`, `GenericService`, etc.).
- `use-api-framework`: API da aplicacao que usa o framework para criar CRUDs rapidamente.

## Tecnologias e Frameworks

- Java 11
- Maven (multi-modulo)
- Spring Boot 2.7.18
- Spring Web
- Spring Data JPA
- H2 Database (memoria, para desenvolvimento)
- Docker e Docker Compose

## Estrutura do projeto

- `pom.xml` (raiz): super-pom e agregador dos modulos.
- `framework-api-restfull-crud/`: codigo reutilizavel de CRUD generico.
- `use-api-framework/`: controllers, entidades, services e repositories da API.
- `scripts/`: automacoes, incluindo gerador de CRUD.

## Requisitos para rodar

- JDK 11 instalado
- Maven 3.9+ (ou wrapper do projeto)
- Docker Desktop (opcional, para rodar via container)

## Comandos basicos (Maven)

Executar na raiz do repositorio (`backend`):

```bash
mvn clean install
```

Compilar apenas o modulo da API com dependencias:

```bash
mvn -pl use-api-framework -am compile
```

Rodar a API localmente:

```bash
mvn -pl use-api-framework -am spring-boot:run
```

Rodar testes:

```bash
mvn test
```

## Comandos basicos (Docker)

Build e subir em background:

```bash
docker-compose up -d --build
```

Ver logs:

```bash
docker-compose logs -f api-rest
```

Parar containers:

```bash
docker-compose down
```

API no Docker:

- URL base: `http://localhost:8081/api`

## Logs da aplicacao (como usar e tratamento de erros)

A aplicacao usa Logback (`use-api-framework/src/main/resources/logback-spring.xml`) e grava logs em:

- Console (tempo real)
- `logs/log-aplicacao-completa.log` (todos os logs da aplicacao)
- `logs/framework-exceptions.log` (somente nivel `ERROR`)

Comandos uteis:

```bash
# Ver logs do container em tempo real
docker-compose logs -f api-rest
```

```bash
# Ver os ultimos logs sem acompanhar
docker-compose logs --tail=200 api-rest
```

```bash
# Filtrar por ERROR no log do container
docker-compose logs api-rest | findstr ERROR
```

### O que e tratado automaticamente

O framework possui um handler global (`FrameworkApiExceptionHandler`) com `@RestControllerAdvice`, que:

- captura erros de validacao (ex.: `BindException`, `MethodArgumentNotValidException`) e retorna `400`;
- captura erros de integridade (`DataIntegrityViolationException`) e retorna `409`;
- captura erros de requisicao invalida (payload invalido, parametro faltando, metodo HTTP invalido) e retorna `400`;
- captura qualquer erro nao tratado e retorna `500`.

Para cada erro, o sistema gera um `errorId` unico e registra detalhes no log (path, metodo, status, IP, usuario e stack trace).  
No retorno da API, a mensagem orienta a informar esse codigo para rastrear rapidamente o problema nos logs.

## Configuracao de ambiente

Arquivo: `use-api-framework/src/main/resources/application-environment.yml`

Boa pratica para chave externa (exemplo Groq):

```yaml
groq:
  api:
    key: "${API_KEY_GROQ_IA}"
```

Evite commitar token fixo em texto plano.

## Gerador de CRUD (novo script)

Script PowerShell criado:

- `scripts/generate-crud.ps1`

Ele gera automaticamente os 6 arquivos no padrao do projeto:

- Entidade
- DTO
- Repository
- Service
- ServiceImpl
- Controller

### Sintaxe

```powershell
.\scripts\generate-crud.ps1 -Entidade <NomeEntidade> -Campos "campo1:Tipo,campo2:Tipo" [-Path "/rota"] [-NoDtoId] [-Overwrite]
```

### Exemplo

```powershell
.\scripts\generate-crud.ps1 -Entidade Marca -Campos "nome:String,paisOrigem:String"
```

Com isso, o endpoint fica em:

- `GET/POST /api/marca`
- `GET/PUT/DELETE /api/marca/{id}`

### Tipos suportados no script

- `String`
- `Long`
- `Integer`
- `Double`
- `Boolean`
- `BigDecimal`

### Opcoes do script

- `-Path "/item-pedido"`: define rota customizada do controller.
- `-NoDtoId`: remove campo `id` do DTO gerado.
- `-Overwrite`: sobrescreve arquivos existentes.

### Depois de gerar

Compile para validar:

```bash
mvn -pl use-api-framework -am compile
```

## Observacoes importantes

- O gerador cobre CRUD simples no padrao atual.
- Relacionamentos complexos (`OneToMany`, `ManyToOne`) podem exigir ajuste manual no service e na entidade.
- Antes de commit, revise os arquivos gerados para aplicar regras de negocio especificas.

