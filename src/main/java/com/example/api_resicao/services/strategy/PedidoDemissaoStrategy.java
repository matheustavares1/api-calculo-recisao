package com.example.api_resicao.services.strategy;

import com.example.api_resicao.dtos.RecisaoRequestDTO;
import com.example.api_resicao.dtos.RecisaoRespostaDTO;
import com.example.api_resicao.model.TipoRecisao;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
@Component
public class PedidoDemissaoStrategy extends BaseCalculoRecisao implements RecisaoStrategy {

    @Override
    public TipoRecisao getTipoRecisao() {
        return TipoRecisao.PEDIDO_DEMISSAO;
    }

    @Override
    public RecisaoRespostaDTO calcular(RecisaoRequestDTO request) {
        BigDecimal saldoSalario = calcularSaldoSalario(request);
        BigDecimal ferias = calcularFeriasProporcionais(request);
        BigDecimal decimoTerceiro = calcularDecimoTerceiro(request);
        BigDecimal total = saldoSalario.add(ferias).add(decimoTerceiro);
        return new RecisaoRespostaDTO(
                saldoSalario,
                ferias,
                decimoTerceiro,
                BigDecimal.ZERO,
                total
        );
    }
}
