package br.com.etec.descarte.controller;

import br.com.etec.descarte.model.DescarteEletronico;
import br.com.etec.descarte.repository.DescarteEletronicoRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/descartes")
public class DescarteEletronicoController {

    private final DescarteEletronicoRepository repository;

    public DescarteEletronicoController(DescarteEletronicoRepository repository) {
        this.repository = repository;
    }

    // GET /api/descartes - lista todos
    @GetMapping
    public List<DescarteEletronico> listar() {
        return repository.findAll();
    }

    // GET /api/descartes/{id} - busca um
    @GetMapping("/{id}")
    public ResponseEntity<DescarteEletronico> buscarPorId(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/descartes - cadastra com 0 pontos e não validado
    @PostMapping
    public ResponseEntity<DescarteEletronico> criar(@Valid @RequestBody DescarteEletronico descarte) {
        descarte.setId(null);
        descarte.setPontosGerados(0);
        descarte.setValidado(false);
        DescarteEletronico salvo = repository.save(descarte);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    // PUT /api/descartes/{id} - corrige peso ou tipo
    @PutMapping("/{id}")
    public ResponseEntity<DescarteEletronico> atualizar(@PathVariable Long id,
                                                        @Valid @RequestBody DescarteEletronico dados) {
        return repository.findById(id)
                .map(descarte -> {
                    descarte.setTipoItem(dados.getTipoItem());
                    descarte.setPesoGramas(dados.getPesoGramas());
                    return ResponseEntity.ok(repository.save(descarte));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/descartes/{id} - exclui
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // POST /api/descartes/{id}/computar-pontos - regra de negócio
    @PostMapping("/{id}/computar-pontos")
    public ResponseEntity<?> computarPontos(@PathVariable Long id) {
        Optional<DescarteEletronico> encontrado = repository.findById(id);
        if (encontrado.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        DescarteEletronico descarte = encontrado.get();

        if (Boolean.TRUE.equals(descarte.getValidado())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Pontuação já homologada para este item.");
        }

        int fator;
        if (descarte.getTipoItem().equals("BATERIA")) {
            fator = 5;
        } else if (descarte.getTipoItem().equals("PLACA")) {
            fator = 4;
        } else if (descarte.getTipoItem().equals("CELULAR_ANTIGO")) {
            fator = 10;
        } else {
            fator = 2; // Cabos e outros componentes
        }

        int pontos = (int) ((descarte.getPesoGramas() / 100.0) * fator);
        descarte.setPontosGerados(pontos);
        descarte.setValidado(true);

        return ResponseEntity.ok(repository.save(descarte));
    }
}