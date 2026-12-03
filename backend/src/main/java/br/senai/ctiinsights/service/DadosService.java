package br.senai.ctiinsights.service;

import br.senai.ctiinsights.controller.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Exclusão de planilhas enviadas (lotes) e dos dados gerados por elas.
 * O banco apaga o resto sozinho: cliente, contrato e estatistica_lote têm ON DELETE CASCADE.
 */
@Service
public class DadosService {

    private final JdbcTemplate jdbc;

    public DadosService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Apaga um envio e tudo que veio dele. */
    @Transactional
    public void excluirLote(Long id) {
        int apagados = jdbc.update("DELETE FROM upload_lote WHERE id = ?", id);
        if (apagados == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "envio não encontrado");
        }
        limparSemUso();
    }

    /** Apaga todos os envios e dados. Usuários NÃO são apagados. Devolve quantos envios saíram. */
    @Transactional
    public int excluirTudo() {
        int apagados = jdbc.update("DELETE FROM upload_lote");
        limparSemUso();
        return apagados;
    }

    /** Consultores, segmentos e serviços que nenhum cliente usa mais. */
    private void limparSemUso() {
        jdbc.update("DELETE FROM consultor WHERE id NOT IN (SELECT consultor_id FROM cliente)");
        jdbc.update("DELETE FROM segmento WHERE id NOT IN (SELECT segmento_id FROM cliente)");
        jdbc.update("DELETE FROM servico WHERE id NOT IN (SELECT servico_id FROM contrato)");
    }
}
