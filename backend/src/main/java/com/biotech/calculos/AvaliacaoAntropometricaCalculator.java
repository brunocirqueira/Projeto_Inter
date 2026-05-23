package com.biotech.calculos;

/**
 * Avaliação antropométrica e preditiva (sem bioimpedância / eletrodos).
 * Classe utilitária com fórmulas científicas usadas na entidade Medicao.
 * Não acessa banco — apenas calcula a partir de peso, altura, idade e sexo.
 */
public final class AvaliacaoAntropometricaCalculator {

    /** Fração de água no tecido magro (constante fisiológica ~73,2%). */
    public static final double AGUA_NO_TECIDO_MAGRO = 0.732;

    private AvaliacaoAntropometricaCalculator() {
        // Construtor privado: só métodos estáticos.
    }

    /** Agrupa todos os resultados retornados por calcular(). */
    public record Resultado(
            double imc,
            double gorduraPct,
            double gorduraKg,
            double massaMagraKg,
            double aguaL,
            double aguaPct,
            double tmb
    ) {}

    /** Orquestra todas as fórmulas em uma única chamada. */
    public static Resultado calcular(double pesoKg, double alturaCm, int idade, String sexo) {
        double imc = calcularImc(pesoKg, alturaCm);
        int sexoCodigo = codigoSexoDeurenberg(sexo);
        double gorduraPct = calcularGorduraDeurenberg(imc, idade, sexoCodigo);
        double gorduraKg = calcularMassaGordaKg(pesoKg, gorduraPct);
        double massaMagraKg = calcularMassaMagraKg(pesoKg, gorduraKg);
        double aguaL = calcularAguaLitros(massaMagraKg);
        double aguaPct = calcularAguaPercentual(aguaL, pesoKg);
        double tmb = calcularTmbMifflinStJeor(pesoKg, alturaCm, idade, sexo);

        return new Resultado(imc, gorduraPct, gorduraKg, massaMagraKg, aguaL, aguaPct, tmb);
    }

    /** IMC = peso (kg) / altura (m)² */
    public static double calcularImc(double pesoKg, double alturaCm) {
        double alturaMetros = alturaCm / 100.0;
        return pesoKg / (alturaMetros * alturaMetros);
    }

    /**
     * Deurenberg: %Gordura = (1,20 × IMC) + (0,23 × Idade) − (10,8 × Sexo) − 5,4
     * Sexo: 1 = masculino, 0 = feminino.
     */
    public static double calcularGorduraDeurenberg(double imc, int idade, int sexoCodigo) {
        return (1.20 * imc) + (0.23 * idade) - (10.8 * sexoCodigo) - 5.4;
    }

    public static int codigoSexoDeurenberg(String sexo) {
        return "M".equalsIgnoreCase(sexo != null ? sexo.trim() : "") ? 1 : 0;
    }

    /** Mifflin-St Jeor (kcal/dia) — taxa metabólica basal estimada. */
    public static double calcularTmbMifflinStJeor(double pesoKg, double alturaCm, int idade, String sexo) {
        double base = (10.0 * pesoKg) + (6.25 * alturaCm) - (5.0 * idade);
        if ("M".equalsIgnoreCase(sexo != null ? sexo.trim() : "")) {
            return base + 5.0;
        }
        return base - 161.0;
    }

    public static double calcularMassaGordaKg(double pesoKg, double gorduraPct) {
        return pesoKg * (gorduraPct / 100.0);
    }

    public static double calcularMassaMagraKg(double pesoKg, double gorduraKg) {
        return pesoKg - gorduraKg;
    }

    /** Água (L) = massa magra (kg) × 0,732 */
    public static double calcularAguaLitros(double massaMagraKg) {
        return massaMagraKg * AGUA_NO_TECIDO_MAGRO;
    }

    /** Água (%) = (água L / peso total) × 100 */
    public static double calcularAguaPercentual(double aguaL, double pesoKg) {
        if (pesoKg <= 0) {
            return 0.0;
        }
        return (aguaL / pesoKg) * 100.0;
    }

}
