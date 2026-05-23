package com.biotech.entities;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade JPA: representa a tabela "usuarios" no banco H2.
 * Um usuário tem várias medições (relação 1:N).
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ID auto-incremento no banco.
    private Long id;

    @Column(nullable = false, length = 80)
    private String nome;

    @Column(nullable = false, unique = true, length = 120) // E-mail único para login.
    private String email;

    @Column(length = 20)
    private String telefone;

    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;

    @Column(nullable = false, length = 128)
    private String senha;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Column(name = "ultima_visita")
    private LocalDateTime ultimaVisita;

    // Campos opcionais para evolução futura do perfil (não usados em todo o fluxo atual).
    @Column(name = "altura_cm")
    private Double alturaCm;

    @Column(name = "peso_atual_kg")
    private Double pesoAtualKg;

    @Column(length = 1)
    private String sexo;

    // mappedBy: o dono da relação é Medicao.usuario; cascade apaga medições órfãs.
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Medicao> medicoes = new ArrayList<>();

    public Usuario() {
        this.criadoEm = LocalDateTime.now();
    }

    public Usuario(String nome, String email, String telefone, LocalDate dataNascimento, String senha) {
        this();
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.dataNascimento = dataNascimento;
        this.senha = senha;
    }

    /** Atualiza data/hora do último login ou acesso ao app. */
    public void registrarVisita() {
        this.ultimaVisita = LocalDateTime.now();
    }

    public void atualizarPerfil(String nome) {
        if (nome != null && !nome.isBlank()) {
            this.nome = nome.trim();
        }
        registrarVisita();
    }

    /** Mantém os dois lados da relação sincronizados (usuário ↔ medição). */
    public void adicionarMedicao(Medicao medicao) {
        medicoes.add(medicao);
        medicao.setUsuario(this);
    }

    public void removerMedicao(Medicao medicao) {
        medicoes.remove(medicao);
        medicao.setUsuario(null);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(LocalDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public LocalDateTime getUltimaVisita() {
        return ultimaVisita;
    }

    public void setUltimaVisita(LocalDateTime ultimaVisita) {
        this.ultimaVisita = ultimaVisita;
    }

    public Double getAlturaCm() {
        return alturaCm;
    }

    public void setAlturaCm(Double alturaCm) {
        this.alturaCm = alturaCm;
    }

    public Double getPesoAtualKg() {
        return pesoAtualKg;
    }

    public void setPesoAtualKg(Double pesoAtualKg) {
        this.pesoAtualKg = pesoAtualKg;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public List<Medicao> getMedicoes() {
        return medicoes;
    }

    public void setMedicoes(List<Medicao> medicoes) {
        this.medicoes = medicoes;
    }
}
