package com.biotech.dto;

import com.biotech.entities.Medicao;

/**
 * JSON de uma medição para o front (nomes em inglês compatíveis com bio-tech.js).
 */
public record MedicaoResponse(
        Long id,
        String date,
        Double weight,
        Integer age,
        String sex,
        Double bmi,
        Double bodyFatPct,
        Double fatKg,
        Double leanKg,
        Double waterPct,
        Double waterL,
        Double tmb
) {
    public static MedicaoResponse from(Medicao m) {
        return new MedicaoResponse(
                m.getId(),
                m.formatarDataPtBr(),
                m.getPesoKg(),
                m.getIdade(),
                m.getSexo(),
                m.getImc(),
                m.getGorduraPct(),
                m.getGorduraKg(),
                m.getMassaMagraKg(),
                m.getAguaPct(),
                m.getAguaL(),
                m.getTmb()
        );
    }
}
