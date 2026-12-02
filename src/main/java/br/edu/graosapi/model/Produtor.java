package br.edu.graosapi.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "produtores")
// Entidade JPA que representa quem produz os lotes de café.
public class Produtor {
    // Chave primária gerada pelo banco.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Dados básicos persistidos do produtor.
    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String municipio;

    // Lado inverso do relacionamento; o campo "produtor" em Lote mantém a chave estrangeira.
    @OneToMany(mappedBy = "produtor")
    private List<Lote> lotes = new ArrayList<>();

    // Getters e setters expõem os dados necessários às camadas da aplicação e ao JPA.
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMunicipio() { return municipio; }
    public void setMunicipio(String municipio) { this.municipio = municipio; }
}
