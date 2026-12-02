# Changelog

## Não lançado
- Catálogo com 102 alongamentos em 14 áreas do corpo, com nome, descrição, medida (tempo ou repetições), lados (completo ou unilateral) e meta (`GET /catalogo`, `GET /catalogo/areas`, `GET /catalogo/{codigo}`).
- Cada usuário pode editar o catálogo. A API guarda só os campos que mudaram, e o que foi editado tem prioridade sobre a base (`PUT /catalogo/{codigo}`). `DELETE /catalogo/{codigo}/personalizacao` volta ao original. Ninguém exclui itens do catálogo.
- Rotinas do usuário (`/rotinas`: listar, buscar, criar, atualizar e excluir), com a ordem dos alongamentos e a meta trocada só na rotina. A resposta traz o tempo estimado em segundos (os unilaterais contam os dois lados).
- Imagens servidas de uma pasta local (`IMAGENS_DIRETORIO`) em `GET /catalogo/{codigo}/imagem`.
- Login pelo cabeçalho do Tailscale (`Tailscale-User-Login`), como no gastos. No perfil `dev` o usuário é fixo.
