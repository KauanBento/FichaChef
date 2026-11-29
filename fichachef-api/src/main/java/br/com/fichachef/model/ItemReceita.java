package br.com.fichachef.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(
    name = "itens_receita",
    // Espelha a restrição UNIQUE composta do SQL que impede repetir o mesmo ingrediente na mesma receita
    uniqueConstraints = @UniqueConstraint(
        name = "uk_itens_receita_receita_ingrediente",
        columnNames = {"receita_id", "ingrediente_id"}
    )
)
public class ItemReceita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Muitos itens pertencem a uma receita.
    // FetchType.LAZY evita carregar a receita inteira do banco se não precisarmos dela.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receita_id", nullable = false) // Nome exato da coluna FK no MySQL
    private Receita receita;

    // Muitos itens de receitas diferentes podem apontar para o mesmo ingrediente do catálogo.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ingrediente_id", nullable = false) // Nome exato da coluna FK no MySQL
    private Ingrediente ingrediente;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidade;

    public ItemReceita() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Receita getReceita() {
        return receita;
    }

    public void setReceita(Receita receita) {
        this.receita = receita;
    }

    public Ingrediente getIngrediente() {
        return ingrediente;
    }

    public void setIngrediente(Ingrediente ingrediente) {
        this.ingrediente = ingrediente;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(BigDecimal quantidade) {
        this.quantidade = quantidade;
    }
}