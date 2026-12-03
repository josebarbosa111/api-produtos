package br.com.aula.produtos.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProdutoRequest(
    @NotBlank @Size(max = 120) String nome,
    @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal preco,
    @NotNull @Min(0) Integer quantidade
) {}
