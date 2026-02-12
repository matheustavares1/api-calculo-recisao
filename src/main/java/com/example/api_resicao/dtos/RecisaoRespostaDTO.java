package com.example.api_resicao.dtos;

import java.math.BigDecimal;

public record RecisaoRespostaDTO(
         BigDecimal saldoSalario,
         BigDecimal feriasProporcionais,
         BigDecimal decimoTerceiroProporcional,
         BigDecimal multaFgts,
         BigDecimal totalRescisao
) {
}
