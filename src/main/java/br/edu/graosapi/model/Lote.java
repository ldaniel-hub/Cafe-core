package br.edu.graosapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "lotes")
// Entidade JPA que representa um lote persistido na tabela "lotes".
public class Lote {
    // Chave primária gerada pelo banco ao inserir um novo lote.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Código único do lote; a coluna não aceita valores nulos.
    @Column(nullable = false, unique = true)
    private String codigo;

    // Tipo ou variedade do café armazenado.
    @Column(nullable = false)
    private String variedade;

    // BigDecimal evita imprecisão de ponto flutuante em quantidades decimais.
    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidadeKg = BigDecimal.ZERO;

    // Muitos lotes podem pertencer ao mesmo produtor; esta entidade é o lado dono.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produtor_id", nullable = false)
    private Produtor produtor;

    // Acesso ao identificador gerado pelo JPA.
    public Long getId() { return id; }
    // Getters e setters permitem ao JPA e às camadas da aplicação ler e atualizar os dados.
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getVariedade() { return variedade; }
    public void setVariedade(String variedade) { this.variedade = variedade; }
    public BigDecimal getQuantidadeKg() { return quantidadeKg; }
    public void setQuantidadeKg(BigDecimal quantidadeKg) { this.quantidadeKg = quantidadeKg; }
    public Produtor getProdutor() { return produtor; }
    public void setProdutor(Produtor produtor) { this.produtor = produtor; }
}
