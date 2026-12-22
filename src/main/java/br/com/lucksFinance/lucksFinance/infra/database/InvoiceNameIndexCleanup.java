package br.com.lucksFinance.lucksFinance.infra.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * O nome da fatura era unico no banco, o que impedia repetir uma conta fixa no mes seguinte.
 * O ddl-auto=update nao remove indices antigos, entao isso e feito aqui. Se ja foi removido, nao faz nada.
 */
@Component
public class InvoiceNameIndexCleanup implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(InvoiceNameIndexCleanup.class);

    private static final String FIND_UNIQUE_NAME_INDEXES = """
            SELECT index_name
            FROM information_schema.statistics
            WHERE table_schema = DATABASE() AND table_name = 'tbl_invoice'
            GROUP BY index_name
            HAVING MAX(non_unique) = 0 AND COUNT(*) = 1 AND MAX(column_name) = 'name'
            """;

    private final JdbcTemplate jdbcTemplate;

    public InvoiceNameIndexCleanup(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            List<String> indexes = jdbcTemplate.queryForList(FIND_UNIQUE_NAME_INDEXES, String.class);
            for (String index : indexes) {
                jdbcTemplate.execute("ALTER TABLE tbl_invoice DROP INDEX `" + index + "`");
                log.info("Indice unico {} removido de tbl_invoice", index);
            }
        } catch (DataAccessException e) {
            log.error("Nao foi possivel remover o indice unico do nome da fatura", e);
        }
    }
}
