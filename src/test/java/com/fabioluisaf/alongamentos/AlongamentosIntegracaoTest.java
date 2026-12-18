package com.fabioluisaf.alongamentos;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fabioluisaf.starter.identidade.TailscaleProvedorIdentidade;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(
    properties = {
      "spring.datasource.url=jdbc:h2:mem:alongamentos;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
      "spring.datasource.username=sa",
      "spring.datasource.password=",
      "api.identidade.provedor=tailscale",
      "api.versao=1.2.3"
    })
@AutoConfigureMockMvc
class AlongamentosIntegracaoTest {

  private static final Path IMAGENS = criarPastaDeImagens();

  private static final String POMBO_EDITADO =
      """
      {"nome":" Pombo no sofá ","descricao":"Do meu jeito","medida":"TEMPO","lados":"UNILATERAL","meta":45}
      """;

  @Autowired private MockMvc mvc;

  @Autowired private ObjectMapper mapper;

  private String ana;
  private String bia;

  @DynamicPropertySource
  static void configurarImagens(DynamicPropertyRegistry registro) {
    registro.add("api.imagens.diretorio", IMAGENS::toString);
  }

  private static Path criarPastaDeImagens() {
    try {
      final var pasta = Files.createTempDirectory("imagens-alongamentos");

      Files.write(pasta.resolve("pombo.webp"), new byte[] {1, 2, 3});

      return pasta;
    } catch (IOException excecao) {
      throw new UncheckedIOException(excecao);
    }
  }

  @BeforeEach
  void configurar() {
    ana = "ana-" + UUID.randomUUID() + "@exemplo.com";
    bia = "bia-" + UUID.randomUUID() + "@exemplo.com";
  }

  @Test
  void recusaRequisicaoSemIdentidade() throws Exception {
    mvc.perform(get("/catalogo"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.dados.mensagem").value("NAO_AUTENTICADO"));
  }

  @Test
  void identificaOUsuarioPeloTailscale() throws Exception {
    mvc.perform(como(ana, get("/me")).header(TailscaleProvedorIdentidade.CABECALHO_NOME, "Ana"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.nome").value("Ana"))
        .andExpect(jsonPath("$.versao").value("1.2.3"));
  }

  @Test
  void listaOCatalogoBaseNaOrdemComAreasEImagens() throws Exception {
    mvc.perform(como(ana, get("/catalogo")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados", hasSize(106)))
        .andExpect(jsonPath("$.dados[15].codigo").value("bastao-por-cima"))
        .andExpect(jsonPath("$.dados[16].codigo").value("bastao-por-baixo"))
        .andExpect(jsonPath("$.dados[68].codigo").value("meio-sapo"))
        .andExpect(jsonPath("$.dados[68].lados").value("UNILATERAL"))
        .andExpect(jsonPath("$.dados[0].codigo").value("inclinacao-lateral-pescoco"))
        .andExpect(jsonPath("$.dados[0].area").value("PESCOCO"))
        .andExpect(jsonPath("$.dados[0].imagem").value(false))
        .andExpect(jsonPath("$.dados[?(@.codigo == 'pombo')].imagem").value(true))
        .andExpect(jsonPath("$.dados[?(@.codigo == 'pombo')].lados").value("UNILATERAL"));
    mvc.perform(como(ana, get("/catalogo/areas")))
        .andExpect(jsonPath("$.dados", hasSize(14)))
        .andExpect(jsonPath("$.dados[0].codigo").value("PESCOCO"))
        .andExpect(jsonPath("$.dados[0].nome").value("Pescoço"));
  }

  @Test
  void personalizacaoValeSoParaQuemEditouEPodeSerDesfeita() throws Exception {
    mvc.perform(
            como(ana, put("/catalogo/pombo"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(POMBO_EDITADO))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.nome").value("Pombo no sofá"))
        .andExpect(jsonPath("$.dados.meta").value(45))
        .andExpect(jsonPath("$.dados.personalizado").value(true));

    mvc.perform(como(ana, get("/catalogo/pombo")))
        .andExpect(jsonPath("$.dados.descricao").value("Do meu jeito"));
    mvc.perform(como(bia, get("/catalogo/pombo")))
        .andExpect(jsonPath("$.dados.nome").value("Pombo"))
        .andExpect(jsonPath("$.dados.meta").value(30))
        .andExpect(jsonPath("$.dados.personalizado").value(false));

    mvc.perform(como(ana, delete("/catalogo/pombo/personalizacao")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.nome").value("Pombo"))
        .andExpect(jsonPath("$.dados.personalizado").value(false));
  }

  @Test
  void salvarIgualAoCatalogoNaoDeixaPersonalizacao() throws Exception {
    final var original =
        mapper
            .readTree(
                mvc.perform(como(ana, get("/catalogo/sapo")))
                    .andReturn()
                    .getResponse()
                    .getContentAsString())
            .path("dados");
    final var mesmoConteudo =
        """
        {"nome":"%s","descricao":"%s","medida":"%s","lados":"%s","meta":%d}
        """
            .formatted(
                original.path("nome").asString(),
                original.path("descricao").asString(),
                original.path("medida").asString(),
                original.path("lados").asString(),
                original.path("meta").asInt());

    mvc.perform(
            como(ana, put("/catalogo/sapo"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(mesmoConteudo))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.personalizado").value(false));
  }

  @Test
  void recusaPersonalizacaoInvalidaOuDeAlongamentoInexistente() throws Exception {
    mvc.perform(
            como(ana, put("/catalogo/nao-existe"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(POMBO_EDITADO))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.dados.mensagem").value("ALONGAMENTO_NAO_ENCONTRADO"));
    mvc.perform(
            como(ana, put("/catalogo/pombo"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    "{\"nome\":\"\",\"descricao\":\"x\",\"medida\":\"TEMPO\",\"lados\":\"COMPLETO\",\"meta\":0}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("ERRO_DE_VALIDACAO"))
        .andExpect(jsonPath("$.dados.errosValidacao", hasSize(2)));
  }

  @Test
  void criaAtualizaEExcluiRotinaSemMisturarUsuarios() throws Exception {
    final var resposta =
        mvc.perform(
                como(ana, post("/rotinas"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {"nome":" Noite ","itens":[{"alongamento":"pombo","meta":45},{"alongamento":"borboleta"}]}
                        """))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.dados.nome").value("Noite"))
            .andExpect(jsonPath("$.dados.segundos").value(45 * 2 + 30))
            .andExpect(jsonPath("$.dados.etapas[0].alongamento.codigo").value("pombo"))
            .andExpect(jsonPath("$.dados.etapas[0].alongamento.imagem").value(true))
            .andExpect(jsonPath("$.dados.etapas[0].meta").value(45))
            .andExpect(jsonPath("$.dados.etapas[0].metaPersonalizada").value(true))
            .andExpect(jsonPath("$.dados.etapas[1].medida").value("TEMPO"))
            .andExpect(jsonPath("$.dados.etapas[1].metaPersonalizada").value(false))
            .andReturn();
    final var id =
        mapper
            .readTree(resposta.getResponse().getContentAsString())
            .path("dados")
            .path("id")
            .asString();

    mvc.perform(como(bia, get("/rotinas"))).andExpect(jsonPath("$.dados", hasSize(0)));
    mvc.perform(como(bia, get("/rotinas/" + id))).andExpect(status().isNotFound());

    mvc.perform(
            como(ana, put("/rotinas/" + id))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"nome":"Noite","itens":[{"alongamento":"borboleta"}]}
                    """))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.etapas", hasSize(1)));
    mvc.perform(como(ana, get("/rotinas")))
        .andExpect(jsonPath("$.dados", hasSize(1)))
        .andExpect(jsonPath("$.dados[0].etapas[0].alongamento.codigo").value("borboleta"));

    mvc.perform(como(ana, delete("/rotinas/" + id))).andExpect(status().isNoContent());
    mvc.perform(como(ana, get("/rotinas"))).andExpect(jsonPath("$.dados", hasSize(0)));
  }

  @Test
  void trocaAMedidaSoNaRotina() throws Exception {
    mvc.perform(
            como(ana, post("/rotinas"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"nome":"Mobilidade","itens":[{"alongamento":"pombo","meta":8,"medida":"REPETICOES"}]}
                    """))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.dados.segundos").value(8 * 3 * 2))
        .andExpect(jsonPath("$.dados.etapas[0].medida").value("REPETICOES"))
        .andExpect(jsonPath("$.dados.etapas[0].meta").value(8))
        .andExpect(jsonPath("$.dados.etapas[0].metaPersonalizada").value(true))
        .andExpect(jsonPath("$.dados.etapas[0].alongamento.medida").value("TEMPO"));

    mvc.perform(
            como(ana, post("/rotinas"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"nome":"Mobilidade","itens":[{"alongamento":"pombo","medida":"REPETICOES"}]}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("ERRO_DE_VALIDACAO"));
  }

  @Test
  void rotinaMostraAPersonalizacaoDoCatalogo() throws Exception {
    mvc.perform(
            como(ana, put("/catalogo/pombo"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(POMBO_EDITADO))
        .andExpect(status().isOk());

    mvc.perform(
            como(ana, post("/rotinas"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"nome":"Manhã","itens":[{"alongamento":"pombo"}]}
                    """))
        .andExpect(jsonPath("$.dados.etapas[0].alongamento.nome").value("Pombo no sofá"))
        .andExpect(jsonPath("$.dados.etapas[0].meta").value(45))
        .andExpect(jsonPath("$.dados.etapas[0].metaPersonalizada").value(false));
  }

  @Test
  void recusaRotinaComAlongamentoInexistenteOuSemNome() throws Exception {
    mvc.perform(
            como(ana, post("/rotinas"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"nome":"Noite","itens":[{"alongamento":"pombo"},{"alongamento":"nao-existe"}]}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("ALONGAMENTO_INEXISTENTE"));
    mvc.perform(
            como(ana, post("/rotinas"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"nome":" ","itens":[]}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(
            jsonPath("$.dados.errosValidacao[0].codigo").value("CAMPO_NAO_PODE_FICAR_VAZIO"));
    mvc.perform(
            como(ana, post("/rotinas"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"nome":"Noite","itens":[{"alongamento":"pombo","meta":0}]}
                    """))
        .andExpect(status().isBadRequest());
  }

  @Test
  void capaDaRotinaEhFotoOuIconeSoDoDono() throws Exception {
    final var resposta =
        mvc.perform(
                como(ana, post("/rotinas"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        """
                        {"nome":"Noite","itens":[]}
                        """))
            .andExpect(jsonPath("$.dados.icone").doesNotExist())
            .andExpect(jsonPath("$.dados.capaVersao").doesNotExist())
            .andReturn();
    final var id =
        mapper
            .readTree(resposta.getResponse().getContentAsString())
            .path("dados")
            .path("id")
            .asString();
    final var jpeg = new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1, 2};

    mvc.perform(
            como(ana, put("/rotinas/" + id + "/icone"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"icone\":\"lua\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.icone").value("lua"));
    mvc.perform(como(ana, get("/rotinas/" + id + "/capa"))).andExpect(status().isNotFound());

    mvc.perform(
            como(
                ana,
                multipart(HttpMethod.PUT, "/rotinas/" + id + "/capa")
                    .file(new MockMultipartFile("arquivo", "capa.jpg", "image/jpeg", jpeg))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.icone").doesNotExist())
        .andExpect(jsonPath("$.dados.capaVersao").isNumber());
    mvc.perform(como(ana, get("/rotinas/" + id + "/capa")))
        .andExpect(status().isOk())
        .andExpect(content().contentType("image/jpeg"))
        .andExpect(content().bytes(jpeg))
        .andExpect(header().string("Cache-Control", "max-age=2592000, private"));
    mvc.perform(como(bia, get("/rotinas/" + id + "/capa"))).andExpect(status().isNotFound());
    mvc.perform(
            como(bia, put("/rotinas/" + id + "/icone"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"icone\":\"sol\"}"))
        .andExpect(status().isNotFound());

    mvc.perform(
            como(
                ana,
                multipart(HttpMethod.PUT, "/rotinas/" + id + "/capa")
                    .file(
                        new MockMultipartFile(
                            "arquivo", "capa.txt", "text/plain", new byte[] {1, 2, 3}))))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("FORMATO_IMAGEM_INVALIDO"));
    mvc.perform(
            como(ana, put("/rotinas/" + id + "/icone"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"icone\":\"Lua Cheia\"}"))
        .andExpect(status().isBadRequest());

    mvc.perform(como(ana, delete("/rotinas/" + id + "/capa")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.capaVersao").doesNotExist());
    mvc.perform(como(ana, get("/rotinas/" + id + "/capa"))).andExpect(status().isNotFound());
    mvc.perform(como(ana, delete("/rotinas/" + id))).andExpect(status().isNoContent());
  }

  @Test
  void fotoDoAlongamentoValeSoParaQuemTrocou() throws Exception {
    final var jpeg = new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 7, 8};

    mvc.perform(
            como(
                ana,
                multipart(HttpMethod.PUT, "/catalogo/pombo/foto")
                    .file(new MockMultipartFile("arquivo", "foto.jpg", "image/jpeg", jpeg))))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.personalizado").value(true))
        .andExpect(jsonPath("$.dados.imagem").value(true))
        .andExpect(jsonPath("$.dados.fotoVersao").isNumber());
    mvc.perform(como(ana, get("/catalogo/pombo/imagem")))
        .andExpect(status().isOk())
        .andExpect(content().contentType("image/jpeg"))
        .andExpect(content().bytes(jpeg));
    mvc.perform(como(bia, get("/catalogo/pombo")))
        .andExpect(jsonPath("$.dados.fotoVersao").doesNotExist());
    mvc.perform(como(bia, get("/catalogo/pombo/imagem")))
        .andExpect(content().contentType("image/webp"));

    mvc.perform(
            como(
                ana,
                multipart(HttpMethod.PUT, "/catalogo/pombo/foto")
                    .file(
                        new MockMultipartFile(
                            "arquivo", "foto.txt", "text/plain", new byte[] {1, 2, 3}))))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("FORMATO_IMAGEM_INVALIDO"));

    mvc.perform(como(ana, delete("/catalogo/pombo/foto")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dados.personalizado").value(false))
        .andExpect(jsonPath("$.dados.fotoVersao").doesNotExist());
    mvc.perform(como(ana, get("/catalogo/pombo/imagem")))
        .andExpect(content().contentType("image/webp"));
  }

  @Test
  void serveAImagemDoAlongamento() throws Exception {
    mvc.perform(como(ana, get("/catalogo/pombo/imagem")))
        .andExpect(status().isOk())
        .andExpect(content().contentType("image/webp"))
        .andExpect(content().bytes(new byte[] {1, 2, 3}))
        .andExpect(header().string("Cache-Control", "max-age=604800, private"));
    mvc.perform(como(ana, get("/catalogo/sapo/imagem"))).andExpect(status().isNotFound());
  }

  @Test
  void locationDaRotinaCriadaUsaOEnderecoEOPrefixoDoNginx() throws Exception {
    mvc.perform(
            como(ana, post("/rotinas"))
                .header("X-Forwarded-Proto", "https")
                .header("X-Forwarded-Host", "fab.exemplo.ts.net")
                .header("X-Forwarded-Prefix", "/api/alongamentos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"nome":"Manhã","itens":[{"alongamento":"pombo","meta":30}]}
                    """))
        .andExpect(status().isCreated())
        .andExpect(
            header()
                .string(
                    "Location",
                    startsWith("https://fab.exemplo.ts.net/api/alongamentos/rotinas/")));
  }

  private <B extends AbstractMockHttpServletRequestBuilder<B>> B como(String login, B requisicao) {
    return requisicao.header(TailscaleProvedorIdentidade.CABECALHO_LOGIN, login);
  }
}
