package br.com.aula.produtos.controller;

import br.com.aula.produtos.dto.ProdutoRequest;
import br.com.aula.produtos.model.Produto;
import br.com.aula.produtos.service.ProdutoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {
    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Produto cadastrar(@Valid @RequestBody ProdutoRequest dados) {
        return service.cadastrar(dados);
    }

    @GetMapping
    public List<Produto> listar() {
        return service.listar();
    }
}
