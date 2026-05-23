package com.biotech.entities;

import com.biotech.calculos.AvaliacaoAntropometricaCalculator;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Entidade JPA: uma avaliação antropométrica salva no histórico do usuário.
 * Armazena entradas (peso, idade, sexo) e resultados calculados (IMC, TMB, etc.).
 */
@Entity
@Table(name = "medicoes")
public class Medicao {

    private static final DateTimeFormatter PT_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false) // Cada medição pertence a um usuário.
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(name = "data_exame", nullable = false)
    private LocalDateTime dataExame;

    @Column(name = "peso_kg", nullable = false)
    private Double pesoKg;

    @Column(nullable = false)
    private Integer idade;

    @Column(nullable = false, length = 1)
    private String sexo; // M ou F

    // Métricas calculadas (persistidas para não recalcular ao listar histórico).
    @Column(nullable = false)
    private Double imc;

    @Column(name = "gordura_pct", nullable = false)
    private Double gorduraPct;

    @Column(name = "gordura_kg", nullable = false)
    private Double gorduraKg;

    @Column(name = "massa_magra_kg", nullable = false)
    private Double massaMagraKg;

    @Column(name = "agua_pct", nullable = false)
    private Double aguaPct;

    @Column(name = "agua_l", nullable = false)
    private Double aguaL;

    @Column(nullable = false)
    private Double tmb;

    public Medicao() {
        this.dataExame = LocalDateTime.now();
    }

    /**
     * Factory: monta a medição, normaliza sexo e dispara os cálculos.
     * Chamado pelo MedicaoService ao criar nova avaliação.
     */
    public static Medicao criarAvaliacao(Usuario usuario, double pesoKg, double alturaCm, int idade, String sexo) {
        Medicao m = new Medicao();
        m.setUsuario(usuario);
        m.setPesoKg(pesoKg);
        m.setIdade(idade);
        m.setSexo(normalizarSexo(sexo));
        m.calcularMetricas(alturaCm);
        return m;
    }

    /** Delega fórmulas ao AvaliacaoAntropometricaCalculator e preenche os campos da entidade. */
    public void calcularMetricas(double alturaCm) {
        AvaliacaoAntropometricaCalculator.Resultado r =
                AvaliacaoAntropometricaCalculator.calcular(pesoKg, alturaCm, idade, sexo);

        this.imc = r.imc();
        this.gorduraPct = r.gorduraPct();
        this.gorduraKg = r.gorduraKg();
        this.massaMagraKg = r.massaMagraKg();
        this.aguaL = r.aguaL();
        this.aguaPct = r.aguaPct();
        this.tmb = r.tmb();
        this.dataExame = LocalDateTime.now();
    }

    private static String normalizarSexo(String sexo) {
        return "M".equalsIgnoreCase(sexo != null ? sexo.trim() : "") ? "M" : "F";
    }

    /** Formato brasileiro para o front exibir no histórico. */
    public String formatarDataPtBr() {
        return dataExame.format(PT_BR);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getDataExame() {
        return dataExame;
    }

    public void setDataExame(LocalDateTime dataExame) {
        this.dataExame = dataExame;
    }

    public Double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(Double pesoKg) {
        this.pesoKg = pesoKg;
    }

    public Integer getIdade() {
        return idade;
    }

    public void setIdade(Integer idade) {
        this.idade = idade;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public Double getImc() {
        return imc;
    }

    public void setImc(Double imc) {
        this.imc = imc;
    }

    public Double getGorduraPct() {
        return gorduraPct;
    }

    public void setGorduraPct(Double gorduraPct) {
        this.gorduraPct = gorduraPct;
    }

    public Double getGorduraKg() {
        return gorduraKg;
    }

    public void setGorduraKg(Double gorduraKg) {
        this.gorduraKg = gorduraKg;
    }

    public Double getMassaMagraKg() {
        return massaMagraKg;
    }

    public void setMassaMagraKg(Double massaMagraKg) {
        this.massaMagraKg = massaMagraKg;
    }

    public Double getAguaPct() {
        return aguaPct;
    }

    public void setAguaPct(Double aguaPct) {
        this.aguaPct = aguaPct;
    }

    public Double getAguaL() {
        return aguaL;
    }

    public void setAguaL(Double aguaL) {
        this.aguaL = aguaL;
    }

    public Double getTmb() {
        return tmb;
    }

    public void setTmb(Double tmb) {
        this.tmb = tmb;
    }
}
