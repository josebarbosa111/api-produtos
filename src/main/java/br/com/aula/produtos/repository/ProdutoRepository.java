package br.com.aula.produtos.repository;

import br.com.aula.produtos.model.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

// O Spring Data JPA implementa os métodos save() e findAll().
public interface ProdutoRepository extends JpaRepository<Produto, Long> {}
