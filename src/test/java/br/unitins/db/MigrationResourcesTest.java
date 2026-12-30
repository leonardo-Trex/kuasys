package br.unitins.db;

import br.unitins.validation.CepValidator;
import br.unitins.validation.IsbnValidator;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.hibernate.validator.constraints.br.CNPJ;
import org.hibernate.validator.constraints.br.CPF;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MigrationResourcesTest {

    private static final List<String> TABELAS_ESPERADAS = List.of(
            "tb_usuario",
            "tb_endereco",
            "tb_editora",
            "tb_quadrinista",
            "tb_quadrinho",
            "tb_colecao",
            "tb_produto",
            "tb_credito",
            "tb_pedido",
            "tb_item_pedido"
    );

    @Test
    void v1DeveCriarTodasAsTabelasDoDominioEImportSqlNaoDeveExistir() throws IOException {
        assertNull(getClass().getClassLoader().getResource("import.sql"),
                "import.sql legado deve ter sido removido.");

        String v1 = lerResource("db/migration/V1__create_initial_schema.sql");
        String v2 = lerResource("db/migration/V2__add_audit_columns.sql");
        for (String tabela : TABELAS_ESPERADAS) {
            assertTrue(v1.contains("CREATE TABLE " + tabela),
                    "Tabela ausente em V1__create_initial_schema.sql: " + tabela);
            assertTrue(v2.contains("ALTER TABLE " + tabela),
                    "Auditoria ausente em V2__add_audit_columns.sql: " + tabela);
        }
        assertTrue(v1.contains("idx_pedido_status_data"),
                "Índice composto idx_pedido_status_data deve existir em V1.");
        assertTrue(v2.contains("criado_por") && v2.contains("atualizado_por"),
                "Colunas criado_por e atualizado_por devem existir em V2.");
    }

    @Test
    void v999DevSeedDeveConterApenasCpfsCnpjsCepsEIsbnsValidos() throws IOException {
        String seed = lerResource("db/dev-seed/V999__dev_seed.sql");

        List<String> cnpjs = extrair(seed, "'(\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2})'");
        List<String> cpfs = extrair(seed, "'(\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2})'");
        List<String> ceps = extrair(seed, "'(\\d{5}-\\d{3})'");
        List<String> isbns = extrair(seed, "'(97[89]-[0-9-]+)'");

        assertFalse(cnpjs.isEmpty(), "Seed deve conter CNPJs.");
        assertFalse(cpfs.isEmpty(), "Seed deve conter CPFs.");
        assertFalse(ceps.isEmpty(), "Seed deve conter CEPs.");
        assertFalse(isbns.isEmpty(), "Seed deve conter ISBNs.");

        CepValidator cepValidator = new CepValidator();
        IsbnValidator isbnValidator = new IsbnValidator();

        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            for (String cnpj : cnpjs) {
                assertTrue(validator.validate(new CnpjHolder(cnpj)).isEmpty(),
                        "CNPJ inválido no seed: " + cnpj);
            }
            for (String cpf : cpfs) {
                assertTrue(validator.validate(new CpfHolder(cpf)).isEmpty(),
                        "CPF inválido no seed: " + cpf);
            }
        }

        for (String cep : ceps) {
            assertTrue(cepValidator.isValid(cep, null), "CEP inválido no seed: " + cep);
        }
        for (String isbn : isbns) {
            assertTrue(isbnValidator.isValid(isbn, null), "ISBN inválido no seed: " + isbn);
        }
    }

    private String lerResource(String path) throws IOException {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(path)) {
            assertNotNull(is, "Resource não encontrado no classpath: " + path);
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static List<String> extrair(String texto, String regex) {
        List<String> encontrados = new ArrayList<>();
        Matcher matcher = Pattern.compile(regex).matcher(texto);
        while (matcher.find()) {
            encontrados.add(matcher.group(1));
        }
        return encontrados;
    }

    private record CnpjHolder(@CNPJ String cnpj) {
    }

    private record CpfHolder(@CPF String cpf) {
    }
}
