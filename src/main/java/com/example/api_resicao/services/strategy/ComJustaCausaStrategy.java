package com.example.api_resicao.services.strategy;

import com.example.api_resicao.dtos.RecisaoRequestDTO;
import com.example.api_resicao.dtos.RecisaoRespostaDTO;
import com.example.api_resicao.model.TipoRecisao;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ComJustaCausaStrategy extends BaseCalculoRecisao implements RecisaoStrategy {
    @Override
    public TipoRecisao getTipoRecisao() {
        return TipoRecisao.COM_JUSTA_CAUSA;
    }

    @Override
    public RecisaoRespostaDTO calcular(RecisaoRequestDTO request) {

        BigDecimal saldoSalario = calcularSaldoSalario(request);
        return new RecisaoRespostaDTO(
                saldoSalario,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                saldoSalario
        );
    }
}
