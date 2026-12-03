package br.senai.ctiinsights.controller;

import br.senai.ctiinsights.service.DadosService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Só ADMIN chega aqui (regra no SecurityConfig: /api/admin/**). */
@RestController
@RequestMapping("/api/admin/lotes")
public class AdminDadosController {

    private final DadosService service;

    public AdminDadosController(DadosService service) {
        this.service = service;
    }

    /** DELETE /api/admin/lotes/3 -> apaga um envio */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        service.excluirLote(id);
    }

    /** DELETE /api/admin/lotes?confirmar=true -> apaga TODOS os envios e dados.
     *  O parâmetro evita apagar tudo por um DELETE enviado sem querer. */
    @DeleteMapping
    public Map<String, Integer> excluirTudo(@RequestParam(defaultValue = "false") boolean confirmar) {
        if (!confirmar) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "envie ?confirmar=true para apagar todos os dados");
        }
        return Map.of("lotesApagados", service.excluirTudo());
    }
}
