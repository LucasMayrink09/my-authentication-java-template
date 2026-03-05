# Template de Autenticação (JWT + Senha Hasheada + Login Social Google/Microsoft)

Template backend para autenticação/autorização com **JWT**, **senhas hasheadas**, e **login social (OAuth2/OIDC) com Google e Microsoft**, incluindo preocupações práticas de segurança como **rate limiting por IP**, **política de senha forte**, **histórico de senhas** e **testes automatizados**.

> Objetivo: servir como base para APIs que precisem de um fluxo completo de identidade (registro, login, JWT stateless, perfil, admin, social login) com uma organização de código clara e extensível.

---

## Stack & Decisões Técnicas

- **Java 24**
- **Spring Boot / Spring Web**
- **Spring Security** (filtros customizados + autenticação por JWT)
- **Spring Data JPA** (persistência)
- **Jakarta EE (`jakarta.*`)** (imports compatíveis com o ecossistema atual)
- **Lombok** (redução de boilerplate)
- **JWT (JJWT / HS256)** para tokens
- **Testes** com **JUnit 5 + Mockito**

---

## Visão Geral da Arquitetura

Organização em camadas (padrão “controller → service → repository”), com componentes de segurança isolados:

- `controller/`
  - Endpoints REST (ex.: `AuthController`, `UserController`, `AdminController`)
- `service/`
  - Regras de negócio e orquestração (ex.: `AuthService`, `UserService`, `SocialService`, `JwtService`, `RateLimitService`)
- `repository/`
  - Acesso a dados (ex.: `UserRepository`)
- `entity/`
  - Modelo persistido (ex.: `User`)
- `security/`
  - Filtros e validações de segurança (ex.: `JwtAuthenticationFilter`, `IpRateLimitFilter`, `StrongPasswordValidator`)
- `dto/`
  - Contratos de entrada/saída da API (ex.: `LoginDTO`, `RegisterResponseDTO`, `SocialLoginDTO`, etc.)
- `exception/`
  - Exceções de domínio e handler global (`GlobalExceptionHandler`, `RegraDeNegocioException`)
- `config/`
  - Configurações de aplicação e segurança (`AppConfig`, `SecurityConfig`)

---

## Funcionalidades (o que este template entrega)

### 1) Autenticação com JWT (stateless)
- Geração e validação de token JWT.
- Claims típicas:
  - `sub` (identificador do usuário)
  - `email`
  - `roles`
  - marcador de **mudança de senha** (útil para invalidar tokens antigos quando a senha muda)

**Por que isso importa?**  
Mesmo com JWT stateless, é comum precisar “invalidar” tokens após eventos críticos (troca de senha, banimento, etc.). Uma estratégia eficiente é carregar no token um “marcador” (ex.: timestamp da última troca) e comparar com o valor atual no banco.

---

### 2) Senhas hasheadas + política de senha forte
- Uso de `PasswordEncoder` para hash seguro.
- Validação de **senha forte** via `StrongPasswordValidator` (ex.: tamanho mínimo, complexidade, etc. — ajustável).
- **Histórico de senhas** para evitar reutilização (boa prática em ambientes corporativos).

---

### 3) Login Social (Google e Microsoft)
- Fluxo via `SocialService` e DTOs dedicados (`SocialLoginDTO`, `SocialProvider`, `SocialUserInfo`).
- A ideia central:
  1. o frontend obtém um token do provider (Google/Microsoft);
  2. o backend valida/consulta informações do usuário com o provider;
  3. vincula/cria usuário local;
  4. emite **JWT do seu sistema** (a API continua stateless e consistente).

**Vantagem:** a sua API não passa a “depender” do token externo para autorizar requisições internas; você normaliza tudo em JWT próprio.

---

### 4) Rate limiting por IP (proteção contra abuso)
- Filtro dedicado (`IpRateLimitFilter`) + serviço (`RateLimitService`)
- Mitiga brute force, credential stuffing e abusos básicos em endpoints sensíveis (login, reset de senha, etc.).

> Em produção, considere evoluir para rate limit distribuído (Redis) se houver múltiplas instâncias.

---

### 5) Fluxos de conta: registro, login, perfil, troca/reset de senha
DTOs indicam os fluxos suportados:
- Registro e retorno (`UserRegistrationDTO`, `RegisterResponseDTO`)
- Login e retorno (`LoginDTO`, `LoginResponseDTO`)
- Troca de senha (`ChangePasswordDTO`)
- Esqueci minha senha / reset (`ForgotPasswordDTO`, `ForgotPasswordResponseDTO`, `ResetPasswordDTO`)
- Perfil (`UserUpdateDTO`, `UserResponseDTO`)

---

## Endpoints (alto nível)

Os controllers sugerem esta separação:

- **Auth**
  - login tradicional (email/senha)
  - registro
  - login social (Google/Microsoft)
  - fluxos de forgot/reset password
- **User**
  - dados do usuário logado
  - atualização de perfil
  - troca de senha
- **Admin**
  - ações administrativas (ex.: banir usuário, remover, etc.)

> Os paths exatos dependem das anotações nos controllers. Se você quiser, eu monto a seção “Endpoints” com rotas e exemplos reais a partir do código fonte.

---

## Configuração (Profiles e Variáveis)

Há múltiplos arquivos:
- `application.yml`
- `application-dev.yml`
- `application-prod.yml`

### JWT
Você precisa definir um secret forte.

Recomendação:
- **mínimo 32 caracteres** (para HMAC-SHA)
- armazenar como variável de ambiente em produção

Exemplo (ilustrativo):
