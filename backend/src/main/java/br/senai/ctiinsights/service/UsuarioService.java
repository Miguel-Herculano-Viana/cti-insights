package br.senai.ctiinsights.service;

import br.senai.ctiinsights.controller.ApiException;
import br.senai.ctiinsights.dto.Dtos.UsuarioResponse;
import br.senai.ctiinsights.model.Usuario;
import br.senai.ctiinsights.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Ações do administrador sobre os usuários. */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final JdbcTemplate jdbc;

    public UsuarioService(UsuarioRepository usuarios, JdbcTemplate jdbc) {
        this.usuarios = usuarios;
        this.jdbc = jdbc;
    }

    public List<UsuarioResponse> listar(Usuario.Status status) {
        List<Usuario> lista = (status == null)
                ? usuarios.findAllByOrderByCriadoEmDesc()
                : usuarios.findByStatusOrderByCriadoEmDesc(status);
        return lista.stream().map(UsuarioResponse::de).toList();
    }

    public UsuarioResponse mudarStatus(Long id, Usuario.Status novo, Long adminId) {
        if (id.equals(adminId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "você não pode mudar o próprio status");
        }
        Usuario u = buscar(id);
        u.setStatus(novo);
        return UsuarioResponse.de(usuarios.save(u));
    }

    /**
     * Apaga o usuário de vez. Os envios que ele fez continuam no sistema,
     * só deixam de apontar para ele ("enviado por" fica vazio).
     * @Transactional: as duas operações acontecem juntas ou nenhuma acontece.
     */
    @Transactional
    public void excluir(Long id, Long adminId) {
        if (id.equals(adminId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "você não pode excluir a própria conta");
        }
        Usuario u = buscar(id);
        jdbc.update("UPDATE upload_lote SET usuario_id = NULL WHERE usuario_id = ?", id);
        usuarios.delete(u);
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "usuário não encontrado"));
    }
}
