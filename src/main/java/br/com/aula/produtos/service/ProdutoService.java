package br.com.aula.produtos.service;

import br.com.aula.produtos.dto.ProdutoRequest;
import br.com.aula.produtos.model.Produto;
import br.com.aula.produtos.repository.ProdutoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProdutoService {
    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    public Produto cadastrar(ProdutoRequest dados) {
        Produto produto = new Produto(dados.nome().trim(), dados.preco(), dados.quantidade());
        return repository.save(produto);
    }

    public List<Produto> listar() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }
}
