# Changelog

## Não lançado
- Três itens novos no catálogo (migration V5), que passa a ter 106: em Ombros, "Bastão por cima da cabeça" e "Bastão por baixo, atrás do corpo" (mobilidade com bastão ou elástico, por repetições); em Virilha, "Meio sapo", logo depois do sapo (uma perna dobrada como no sapo e a outra estendida para o lado, um lado de cada vez).

## 1.0.0
- Primeira versão em produção (Spring Boot 4.1.3, migrations V1 a V4).
- Catálogo com 103 alongamentos em 14 áreas do corpo, com nome, descrição, medida (tempo ou repetições), lados (completo ou unilateral) e meta (`GET /catalogo`, `GET /catalogo/areas`, `GET /catalogo/{codigo}`).
- Cada usuário pode editar o catálogo. A API guarda só os campos que mudaram, e o que foi editado tem prioridade sobre a base (`PUT /catalogo/{codigo}`). `DELETE /catalogo/{codigo}/personalizacao` volta ao original. Ninguém exclui itens do catálogo.
- Rotinas do usuário (`/rotinas`: listar, buscar, criar, atualizar e excluir), com a ordem dos alongamentos e a meta trocada só na rotina. A meta da rotina pode mudar de medida: o mesmo alongamento vale por tempo (alongamento) ou por repetições (mobilidade). A resposta traz o tempo estimado em segundos (os unilaterais contam os dois lados).
- Imagens servidas de uma pasta local (`IMAGENS_DIRETORIO`) em `GET /catalogo/{codigo}/imagem`.
- Login pelo cabeçalho do Tailscale (`Tailscale-User-Login`), como no gastos. No perfil `dev` o usuário é fixo.
