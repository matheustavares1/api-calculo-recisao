package com.example.api_resicao.dtos;

import com.example.api_resicao.model.TipoRecisao;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecisaoRequestDTO (

         BigDecimal salarioMensal,
         LocalDate dataAdmissao,
        LocalDate dataDemissao,
        TipoRecisao tipoRescisao,
        BigDecimal saldoFgts
)
{
}
