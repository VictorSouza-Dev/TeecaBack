# Teca — Backend

API da Teca: catálogo de produtos, favoritos, carrinhos, pedidos com pagamento simulado,
cupons e painel administrativo com auditoria de acessos. O frontend Angular fica em um
repositório separado.

## Tecnologias

Java 21, Quarkus, Hibernate ORM com Panache, Flyway, PostgreSQL, JWT e MapStruct.

## Funcionalidades

- Cadastro, login por cookie `httpOnly` e perfis de usuário e administrador
- Catálogo com busca, filtro por categoria, ordenação e favoritos
- Vários carrinhos por usuário
- Checkout com frete, cupom de desconto e controle de estoque
- Pagamento simulado (PIX, cartão de crédito e boleto), cancelamento e estorno
- Painel administrativo: produtos, categorias, usuários, carrinhos, pedidos, cupons e auditoria

## Estrutura

| Pacote       | Responsabilidade                                     |
| ------------ | ---------------------------------------------------- |
| `controller` | Rotas HTTP                                           |
| `model.bo`   | Regras de negócio                                    |
| `model.dao`  | Consultas ao banco                                   |
| `model.entity` | Entidades JPA                                      |
| `model.dto`  | Objetos de entrada e saída da API                    |
| `shared`     | Tratamento de erros, filtros, auditoria e validações |

## Como executar

### Pré-requisitos

- JDK 21
- PostgreSQL em `localhost:5432`, com um banco chamado `AAAA`

Usuário e senha do banco ficam em `src/main/resources/application.properties`.

### Chaves do JWT

O backend lê `secrets/privateKey.pem` e `secrets/publicKey.pem`, que não são versionadas.
Se não existirem, gere-as na raiz deste projeto:

```bash
mkdir secrets
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out secrets/privateKey.pem
openssl rsa -pubout -in secrets/privateKey.pem -out secrets/publicKey.pem
```

### Execução (porta 8080)

Na **primeira execução com o banco vazio**, o Hibernate precisa criar as tabelas que as migrations
do Flyway não criam:

```powershell
.\mvnw.cmd quarkus:dev "-Dquarkus.hibernate-orm.schema-management.strategy=update"
```

Nas execuções seguintes:

```powershell
.\mvnw.cmd quarkus:dev
```

No Linux ou macOS, use `./mvnw` no lugar de `.\mvnw.cmd`.

## Contas para demonstração

Criadas automaticamente no modo de desenvolvimento:

| Perfil        | E-mail            | Senha      |
| ------------- | ----------------- | ---------- |
| Administrador | `admin@gmail.com` | `12345678` |
| Usuário       | `teste@gmail.com` | `123456`   |

O administrador só é criado se ainda não existir nenhum no banco.

## Limitações conhecidas

- Os pagamentos são apenas simulados.
- A recuperação de senha não envia e-mail: o envio ainda não está configurado.
- O backend ainda não tem testes automatizados.
- O cookie de sessão usa `secure=false`, adequado apenas para execução local em HTTP.
- A auditoria grava o IP da conexão. Atrás de um proxy reverso confiável, é preciso habilitar
  `quarkus.http.proxy.proxy-address-forwarding` e restringir `quarkus.http.proxy.trusted-proxies`.
