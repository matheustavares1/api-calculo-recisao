package com.example.api_resicao.services.strategy;

import com.example.api_resicao.dtos.RecisaoRequestDTO;
import com.example.api_resicao.dtos.RecisaoRespostaDTO;
import com.example.api_resicao.model.TipoRecisao;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class SemJustaCausaStrategy extends BaseCalculoRecisao implements RecisaoStrategy {
    @Override
    public TipoRecisao getTipoRecisao() {
        return TipoRecisao.SEM_JUSTA_CAUSA;
    }

    @Override
    public RecisaoRespostaDTO calcular(RecisaoRequestDTO request) {


        BigDecimal saldo = calcularSaldoSalario(request);
        BigDecimal ferias = calcularFeriasProporcionais(request);
        BigDecimal decimo = calcularDecimoTerceiro(request);
        BigDecimal multa = calcularMultaFgts(request);

        BigDecimal total = saldo.add(ferias).add(decimo).add(multa);

        return new RecisaoRespostaDTO(saldo, ferias, decimo, multa, total);
    }
}
