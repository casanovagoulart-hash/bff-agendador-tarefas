# 🚀 Ecossistema Agendador de Tarefas — Microsserviços, Cibersegurança & Agente de IA

![Java](https://shields.io)
![Spring Boot](https://shields.io)
![Spring AI](https://shields.io)
![Spring Security](https://shields.io)
![PostgreSQL](https://shields.io)
![MongoDB](https://shields.io)
![MySQL](https://shields.io)
![Twilio](https://shields.io)
![Docker](https://shields.io)


API Gateway / **BFF (Backend for Frontend)** desenvolvido em **Java 17** e **Spring Boot**, 
responsável por orquestrar um ecossistema distribuído de microsserviços para gestão de usuários, 
consulta de CEP, agendamento de tarefas, disparos automáticos de notificações por e-mail e 
**agendamento autônomo via Agente de Inteligência Artificial Generativa (Spring AI + Google Gemini)**.

Além das regras de negócio, este projeto atua como um **laboratório prático de DevSecOps e Cibersegurança**, 
implementando defesa em profundidade, política CORS estrita, auditoria forense de requisições e armadilhas ativas (*Honeypots*).

## 🧹 Governança de Código Moderno & Auditoria DevSecOps

Neste ecossistema de microsserviços, adotamos uma política ativa de **higiene de código e atualização contínua**, 
substituindo práticas legadas por ferramentas automatizadas de análise estática e segurança.

### 1. Por que não utilizamos `@Deprecated` nem mantemos código obsoleto?
* **Escopo de Microsserviços vs. Bibliotecas Públicas:** A anotação `@Deprecated` faz sentido apenas em SDKs ou 
* bibliotecas públicas onde terceiros precisam de um período de transição antes da quebra de contrato. 
* Em microsserviços internos sob nosso controle, manter métodos ou DTOs marcados como depreciados apenas acumula dívida técnica.
* **Redução da Superfície de Ataque:** Código antigo ou não utilizado (*Dead Code*) frequentemente carrega validações defasadas e 
* dependências inseguras. Na engenharia moderna, o que se torna obsoleto é **removido imediatamente** — o histórico de commits do **Git** 
* já garante a rastreabilidade completa caso seja necessário consultar versões anteriores.
* **Alinhamento com a Evolução da JVM:** Com a desativação permanente de APIs antigas nas versões recentes do Java 
* como o fim do *Security Manager* nas JEPs 411 e 486 e a substituição de construtores inseguros de `URL` e `Locale`), 
* priorizamos o uso nativo de APIs modernas (`java.time`, `URI`, `SecretKey` tipada e `JSpecify` para *Null-Safety*).

---

### 2. Ferramentas de Varredura e Blindagem no Build

Em vez de depender de revisões manuais para encontrar código defasado ou vulnerável, o projeto utiliza três camadas automatizadas de inspeção:

#### A. Compilação Estrita (`javac -Xlint`)
Configurado diretamente no `maven-compiler-plugin` (`pom.xml`), obriga o compilador Java a auditar cada classe durante o build e 
alertar imediatamente caso alguma biblioteca externa depreciada ou conversão de tipo insegura (*unchecked cast*) seja invocada:

```xml
<compilerArgs>
    <arg>-Xlint:deprecation</arg>
    <arg>-Xlint:unchecked</arg>
</compilerArgs>
```

#### B. Scanner de Vulnerabilidades em Dependências e Containers (Trivy)
Utilizamos o **Aqua Trivy** via container efêmero (`--rm`) para varrer o sistema de arquivos do projeto (`pom.xml`, `build.gradle`, 
`Dockerfile` e `docker-compose.yml`), cruzando todas as bibliotecas de terceiros contra bases globais de **CVEs** e 
filtrando apenas falhas de severidade **Alta (`HIGH`)** e **Crítica (`CRITICAL`)**:

```powershell
docker run --rm -v "${PWD}:/project" aquasec/trivy fs /project --severity HIGH,CRITICAL
```

#### C. Análise Estática de Qualidade e Segurança (SonarQube)
Integrado via plugin oficial no Maven e no Gradle (`SONAR_TOKEN` externalizado no ambiente), realiza a inspeção contínua 
de **SAST** (*Static Application Security Testing*), garantindo nota **A** em confiabilidade, manutenibilidade, cobertura 
de *Security Hotspots* e zero segredos *hardcoded*.



---

## 🏗️ Arquitetura do Sistema

Toda a infraestrutura é containerizada e isolada em uma rede interna Docker (`backend-net`), expondo apenas a porta de entrada do BFF (`8083`) para o exterior:

```text
[ Cliente / Swagger UI ]
          │
          ▼ (Porta 8083 - Única exposta)
┌──────────────────────────────────────────────────────────┐
│                  BFF-AGENDADOR-TAREFAS                   │
│  • CorsFilter (Whitelist Explícita de Origens)           │
│  • SecurityAuditFilter (Log Forense + Anti-CRLF)         │
│  • HoneypotController (Detecção de Scanners/Invasão)     │
│  • JwtFilter (Validação Stateless HS512)                 │
│  • AssistenteController + AgendaTools (Spring AI @Tool)  │──► [ Google Gemini API ]
│  • CronService (@Scheduled a cada 5 min)                 │
└──────┬──────────────────────┬─────────────────────┬──────┘
       │ OpenFeign            │ OpenFeign           │ OpenFeign
       ▼ (8080)               ▼ (8081)              ▼ (8082)
┌──────────────┐       ┌──────────────┐      ┌──────────────┐
│   USUARIO    │       │  AGENDADOR   │      │ NOTIFICACAO  │
│  (Java/JPA)  │       │ (Java/Mongo) │      │ (Java/SMTP)  │
└──────┬───────┘       └──────┬───────┘      └──────┬───────┘
       │                      │                     │
       ▼                      ▼                     ▼
 [ PostgreSQL ]          [ MongoDB ]         [ Gmail SMTP ]
```

### Microsserviços Integrados
1. **`bff-agendador-tarefas` (Porta `8083`):** Orquestrador central, validação de tokens JWT, integração com ViaCEP, rotina agendada (`CronService`), **Agente de IA (`Spring AI`)** e camada de defesa/auditoria.
2. **`usuariogradlegroovy` (Interna `8080`):** Cadastro, autenticação, geração de tokens JWT, criptografia de senhas (`BCrypt`) e persistência relacional no **PostgreSQL**.
3. **`agendador-tarefas` (Interna `8081`):** Gerenciamento do ciclo de vida das tarefas (`PENDENTE` / `NOTIFICADO`) com persistência orientada a documentos no **MongoDB**.
4. **`notificacao` (Interna `8082`):** Serviço dedicado ao envio transacional de e-mails via protocolo SMTP.

---

## 🤖 Arquitetura do Agente de IA Generativa (UML & Fluxo de Dados)

O endpoint `POST /assistente/chat` transforma solicitações em linguagem natural (ex: *"Agende início de férias para segunda-feira às 12:00"*) 
em ações reais no banco de dados utilizando **Function Calling (`@Tool`)** com o modelo **`gemini-4-hydrogen`**.

### Diagrama UML de Sequência (Execução Agêntica)

```text
┌─────────┐      ┌─────────────────┐      ┌─────────────────┐      ┌──────────────────┐      ┌───────────────────┐
│ Cliente │      │Filtros Security │      │AssistenteCtrl + │      │Google Gemini API │      │ AgendadorService  │
│(Swagger)│      │(CORS/Audit/JWT) │      │ChatClient/Tools │      │(gemini-4-hydrogen│      │ (Feign + MongoDB) │
└────┬────┘      └────────┬────────┘      └────────┬────────┘      └────────┬─────────┘      └─────────┬─────────┘
     │                    │                        │                        │                          │
     │ 1. POST /assistente/chat                    │                        │                          │
     │    + Bearer Token + Prompt                  │                        │                          │
     ├───────────────────►│                        │                        │                          │
     │                    │ 2. Valida CORS, Audita │                        │                          │
     │                    │    IP & JWT (HS512)    │                        │                          │
     │                    ├───────────────────────►│                        │                          │
     │                    │                        │ 3. Vincula AgendaTools │                          │
     │                    │                        │    ao Token JWT atual  │                          │
     │                    │                        │                        │                          │
     │                    │                        │ 4. Prompt + Esquema    │                          │
     │                    │                        │    das @Tools (HTTPS)  │                          │
     │                    │                        ├───────────────────────►│                          │
     │                    │                        │                        │                          │
     │                    │                        │ 5. Tool Call:          │                          │
     │                    │                        │    obterDataHoraAtual()│                          │
     │                    │                        │◄───────────────────────┤                          │
     │                    │                        │                        │                          │
     │                    │                        │ 6. Data Atual          │                          │
     │                    │                        │    (dd-MM-yyyy HH:mm)  │                          │
     │                    │                        ├───────────────────────►│                          │
     │                    │                        │                        │                          │
     │                    │                        │ 7. Tool Call:          │                          │
     │                    │                        │    criarTarefa(dados)  │                          │
     │                    │                        │◄───────────────────────┤                          │
     │                    │                        │                        │                          │
     │                    │                        │ 8. POST /tarefas (OpenFeign + JWT)                │
     │                    │                        ├──────────────────────────────────────────────────►│
     │                    │                        │                        │                          │ 9. Grava
     │                    │                        │                        │                          │    MongoDB
     │                    │                        │ 10. TarefaDTOResponse (ID + Data)                 │
     │                    │                        │◄──────────────────────────────────────────────────┤
     │                    │                        │                        │                          │
     │                    │                        │ 11. Retorno da Tool    │                          │
     │                    │                        ├───────────────────────►│                          │
     │                    │                        │                        │                          │
     │                    │                        │ 12. Resposta Final     │                          │
     │                    │                        │     em Português       │                          │
     │                    │                        │◄───────────────────────┤                          │
     │                    │                        │                        │                          │
     │ 13. HTTP 200 OK + Confirmação Formatada     │                        │                          │
     │◄───────────────────┴────────────────────────┘                        │                          │
```

### Argumentação Técnica do Fluxo de Dados

1. Barreira de Borda e Zero Trust (Passos 1 a 3): Antes de qualquer consumo de cota de IA, a requisição é validada por CorsFilter, 
   SecurityAuditFilter e JwtFilter. O AssistenteController instancia AgendaTools vinculando-o exclusivamente ao tokenJwt da sessão atual, 
   impedindo que tentativas de Prompt Injection criem ou consultem tarefas em nome de terceiros (Prevenção contra IDOR).
2. Aterramento Temporal (Temporal Grounding, Passos 4 a 6): Como modelos de linguagem não possuem relógio interno em tempo real, 
   o agente invoca obterDataHoraAtual() antes de criarTarefa(), eliminando alucinações de calendário e calculando expressões 
   relativas ("amanhã", "segunda-feira") de forma determinística.
3. Desacoplamento via BFF e Persistência Poliglota (Passos 7 a 10): O AgendaTools não acessa o banco diretamente; 
   ele delega ao TarefaService via OpenFeign, garantindo que todas as validações de negócio e o ciclo posterior de disparo 
   de e-mails (CronService + notificacao-service) ocorram normalmente.
4. Resiliência e Tratamento Defensivo (Passos 11 a 13): A normalização de formatos de data e o tratamento explícito 
   de exceções dentro das ferramentas evitam ciclos repetitivos de chamada (tool loops) e 
   devolvem feedback claro ao usuário.