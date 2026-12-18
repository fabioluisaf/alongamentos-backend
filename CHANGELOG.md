# Changelog

## 1.3.2
- Spring Boot atualizado de 4.1.3 para 4.2.1, springdoc de 3.2.0 para 3.3.0 e `fab-io-spring-boot-starter` para 1.1.0. Sem mudança na API nem no banco.
- `server.forward-headers-strategy` vira `server.request.header.forwarded.strategy`, com `use-prefix: true`: a 4.2 passou a ignorar o `X-Forwarded-Prefix` por padrão, e sem isso o `Location` das respostas 201 perderia o `/api/alongamentos` do nginx. Um teste cobre esse caso.

## 1.3.1
- Respostas, erros, identidade, relógio e `EntidadeBase` passam a vir do `fab-io-spring-boot-starter` 1.0.0 (GitHub Packages), compartilhado com o gerenciador de gastos. Sem mudança no banco; as propriedades continuam em `api.*`.
- Ganha os tratamentos de erro que só o gastos tinha: ordenação por campo inexistente (`?sort=`) responde 400 `ORDENACAO_INVALIDA` em vez de 500; data em formato errado no corpo responde `ERRO_DE_VALIDACAO` com `FORMATO_INVALIDO` no campo; arquivo acima do limite do servidor responde `ARQUIVO_MUITO_GRANDE`.
- O log ao subir passa a ser `alongamentos versão X.Y.Z` (vem do `spring.application.name`).
- O build precisa de login no GitHub Packages: `~/.m2/settings.xml` com o servidor `github` na máquina, o secret `PACKAGES_TOKEN` na Pipeline, e o `docker compose up --build` usa esse mesmo `settings.xml`.

## 1.3.0
- Tempo estimado da rotina (`segundos`) conta 3 s por repetição nos exercícios por repetições, dobrando nos unilaterais. Antes eles contavam 0 s. Sem mudança no banco.

## 1.2.1
- Limpeza interna: testes dos services de catálogo, foto, rotina e capa; `Rotina` e as entidades sem setters; a escolha entre a foto do usuário e a imagem base saiu do controller para o service. Sem mudança na API nem no banco.

## 1.2.0
- Capa da rotina (migration V6): foto enviada pelo usuário (`PUT /rotinas/{id}/capa`, multipart, até 1 MB, PNG, JPEG ou WebP) ou ícone (`PUT /rotinas/{id}/icone`); `DELETE /rotinas/{id}/capa` remove. A rotina traz `icone` e `capaVersao`, e `GET /rotinas/{id}/capa` serve a foto.
- Lados escolhidos na rotina (migration V7): cada item da rotina pode ser completo ou unilateral (`lados`), só junto de uma meta própria. O tempo estimado da rotina usa os lados escolhidos.
- Foto do alongamento só do usuário (migration V8): `PUT /catalogo/{codigo}/foto` troca e `DELETE /catalogo/{codigo}/foto` volta à original. `GET /catalogo/{codigo}/imagem` serve a foto do usuário quando existe, e o alongamento traz `fotoVersao` para o front versionar o endereço. Voltar ao original (`DELETE /catalogo/{codigo}/personalizacao`) também remove a foto.
- Erros de imagem com códigos comuns à capa e à foto: `IMAGEM_OBRIGATORIA`, `IMAGEM_MUITO_GRANDE` e `FORMATO_IMAGEM_INVALIDO`.

## 1.1.0
- Três itens novos no catálogo (migration V5), que passa a ter 106: em Ombros, "Bastão por cima da cabeça" e "Bastão por baixo, atrás do corpo" (mobilidade com bastão ou elástico, por repetições); em Virilha, "Meio sapo", logo depois do sapo (uma perna dobrada como no sapo e a outra estendida para o lado, um lado de cada vez).

## 1.0.0
- Primeira versão em produção (Spring Boot 4.1.3, migrations V1 a V4).
- Catálogo com 103 alongamentos em 14 áreas do corpo, com nome, descrição, medida (tempo ou repetições), lados (completo ou unilateral) e meta (`GET /catalogo`, `GET /catalogo/areas`, `GET /catalogo/{codigo}`).
- Cada usuário pode editar o catálogo. A API guarda só os campos que mudaram, e o que foi editado tem prioridade sobre a base (`PUT /catalogo/{codigo}`). `DELETE /catalogo/{codigo}/personalizacao` volta ao original. Ninguém exclui itens do catálogo.
- Rotinas do usuário (`/rotinas`: listar, buscar, criar, atualizar e excluir), com a ordem dos alongamentos e a meta trocada só na rotina. A meta da rotina pode mudar de medida: o mesmo alongamento vale por tempo (alongamento) ou por repetições (mobilidade). A resposta traz o tempo estimado em segundos (os unilaterais contam os dois lados).
- Imagens servidas de uma pasta local (`IMAGENS_DIRETORIO`) em `GET /catalogo/{codigo}/imagem`.
- Login pelo cabeçalho do Tailscale (`Tailscale-User-Login`), como no gastos. No perfil `dev` o usuário é fixo.
