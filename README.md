# alongamentos

API do app de alongamentos do Fab.io: catálogo de alongamentos por área do corpo, personalização do catálogo por usuário e rotinas.

Confira o [changelog](CHANGELOG.md) para acompanhar as alterações do projeto.

## Rodando localmente

Variáveis obrigatórias: `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`. Com o perfil `dev`, o usuário é fixo (`dev@local`) e o Swagger fica em `/swagger`.

```
SPRING_PROFILES_ACTIVE=dev PORTA_APP=8081 DB_URL=jdbc:postgresql://localhost:5432/alongamentos_des ./mvnw spring-boot:run
```

O front (`fab-io-frontend-angular`) encaminha `/api/alongamentos` para a porta 8081.

## Imagens

O repositório não guarda imagens. A API serve as imagens da pasta `IMAGENS_DIRETORIO`, com um arquivo por alongamento, nomeado pelo código (`pombo.webp`, `sapo.jpg`, `crianca.png`). Sem a pasta, o catálogo funciona sem imagens.
