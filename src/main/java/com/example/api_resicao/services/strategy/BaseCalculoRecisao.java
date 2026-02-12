package com.example.api_resicao.services.strategy;

import com.example.api_resicao.dtos.RecisaoRequestDTO;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Classe base abstrata para cálculo de rescisão trabalhista.
 * Implementa o padrão Strategy, fornecendo métodos comuns de cálculo
 * que podem ser reutilizados pelas estratégias específicas de cada tipo de demissão.
 */
public abstract class BaseCalculoRecisao {

    // ==================== CONSTANTES ====================

    /** Número de meses em um ano para cálculos proporcionais */
    protected static final BigDecimal MESES_ANO = new BigDecimal("12");

    /** Divisor para cálculo de 1/3 de férias */
    protected static final BigDecimal UM_TERCO = new BigDecimal("3");

    /** Percentual da multa de FGTS (40%) para demissão sem justa causa */
    protected static final BigDecimal MULTA_FGTS_40 = new BigDecimal("0.40");

    /**
     * Número mínimo de dias trabalhados em um mês para considerar
     * como mês completo no cálculo proporcional (regra dos 15 dias)
     */
    protected static final int DIAS_MINIMOS_MES_PROPORCIONAL = 15;

    // ==================== MÉTODOS DE CÁLCULO ====================

    /**
     * Calcula o saldo de salário do mês da demissão.
     *
     * Regra: O funcionário tem direito aos dias trabalhados no mês da rescisão.
     * O cálculo considera o número real de dias do mês (28, 29, 30 ou 31).
     *
     * Exemplo: Demissão em 15/03/2024
     * - Salário: R$ 3.000,00
     * - Março tem 31 dias
     * - Cálculo: (3.000 / 31) * 15 = R$ 1.451,61
     *
     * @param request Dados da rescisão contendo salário e data de demissão
     * @return Valor do saldo de salário proporcional aos dias trabalhados
     */
    protected BigDecimal calcularSaldoSalario(RecisaoRequestDTO request) {
        // Quantos dias o funcionário trabalhou no mês da demissão
        int diasTrabalhados = request.dataDemissao().getDayOfMonth();

        // Total de dias do mês (importante para meses com 28, 29, 30 ou 31 dias)
        int diasDoMes = request.dataDemissao().lengthOfMonth();

        // Calcula: (salário mensal / dias do mês) * dias trabalhados
        return request.salarioMensal()
                .multiply(BigDecimal.valueOf(diasTrabalhados))
                .divide(BigDecimal.valueOf(diasDoMes), 2, RoundingMode.HALF_UP);
    }

    /**
     * Calcula as férias proporcionais + 1/3 constitucional.
     *
     * Regra: O funcionário tem direito a 1/12 de férias por mês trabalhado
     * no período aquisitivo incompleto, mais 1/3 desse valor (Art. 7º, XVII da CF).
     *
     * Observação: Este método calcula apenas férias proporcionais.
     * Férias vencidas (períodos aquisitivos completos) devem ser calculadas separadamente.
     *
     * Exemplo: Trabalhou 8 meses
     * - Salário: R$ 3.000,00
     * - Férias: (3.000 * 8) / 12 = R$ 2.000,00
     * - 1/3: 2.000 / 3 = R$ 666,67
     * - Total: R$ 2.666,67
     *
     * @param request Dados da rescisão
     * @return Valor de férias proporcionais + 1/3
     */
    protected BigDecimal calcularFeriasProporcionais(RecisaoRequestDTO request) {
        // Calcula quantos meses (ou fração) foram trabalhados
        BigDecimal meses = calcularMesesProporcionais(
                request.dataAdmissao(),
                request.dataDemissao()
        );

        // Calcula o valor base das férias: (salário * meses) / 12
        BigDecimal ferias = request.salarioMensal()
                .multiply(meses)
                .divide(MESES_ANO, 2, RoundingMode.HALF_UP);

        // Calcula 1/3 constitucional das férias
        BigDecimal umTerco = ferias.divide(UM_TERCO, 2, RoundingMode.HALF_UP);

        // Retorna férias + 1/3
        return ferias.add(umTerco);
    }

    /**
     * Calcula o 13º salário proporcional.
     *
     * Regra: O funcionário tem direito a 1/12 do 13º por mês trabalhado no ano.
     *
     * Exemplo: Demissão em abril (trabalhou 4 meses no ano)
     * - Salário: R$ 3.000,00
     * - 13º proporcional: (3.000 * 4) / 12 = R$ 1.000,00
     *
     * @param request Dados da rescisão
     * @return Valor do 13º salário proporcional
     */
    protected BigDecimal calcularDecimoTerceiro(RecisaoRequestDTO request) {
        // Calcula quantos meses foram trabalhados no ano corrente
        BigDecimal meses = calcularMesesProporcionais(
                request.dataAdmissao(),
                request.dataDemissao()
        );

        // Calcula: (salário * meses) / 12
        return request.salarioMensal()
                .multiply(meses)
                .divide(MESES_ANO, 2, RoundingMode.HALF_UP);
    }

    /**
     * Calcula a multa de 40% sobre o FGTS.
     *
     * Regra: Em demissões sem justa causa, o empregador deve pagar
     * 40% do saldo total do FGTS como multa rescisória.
     *
     * Observação: Este valor só é devido em demissões SEM justa causa.
     * As strategies específicas devem decidir se aplicam ou não este cálculo.
     *
     * Exemplo: Saldo FGTS de R$ 10.000,00
     * - Multa: 10.000 * 0,40 = R$ 4.000,00
     *
     * @param request Dados da rescisão contendo o saldo de FGTS
     * @return Valor da multa de 40% sobre o FGTS
     */
    protected BigDecimal calcularMultaFgts(RecisaoRequestDTO request) {
        return request.saldoFgts()
                .multiply(MULTA_FGTS_40)
                .setScale(2, RoundingMode.HALF_UP);
    }

    // ==================== MÉTODOS AUXILIARES ====================

    /**
     * Calcula a quantidade de meses trabalhados aplicando a regra dos 15 dias.
     *
     * Regra dos 15 dias: Se o funcionário trabalhou 15 ou mais dias em um mês,
     * esse mês conta como completo para fins de cálculos proporcionais.
     * Se trabalhou menos de 15 dias, o mês não é contabilizado.
     *
     * Exemplos:
     * 1) Admissão: 01/01/2024, Demissão: 14/03/2024
     *    - Janeiro: completo
     *    - Fevereiro: completo
     *    - Março: 14 dias (não conta)
     *    - Total: 2 meses
     *
     * 2) Admissão: 01/01/2024, Demissão: 15/03/2024
     *    - Janeiro: completo
     *    - Fevereiro: completo
     *    - Março: 15 dias (conta como completo)
     *    - Total: 3 meses
     *
     * @param dataAdmissao Data de início do vínculo empregatício
     * @param dataDemissao Data de término do vínculo empregatício
     * @return Quantidade de meses trabalhados (aplicando regra dos 15 dias)
     */
    protected BigDecimal calcularMesesProporcionais(LocalDate dataAdmissao, LocalDate dataDemissao) {
        // Calcula quantos meses completos existem entre as datas
        // Exemplo: 15/01 a 20/03 = 2 meses completos (fev e mar parcial)
        long mesesCompletos = ChronoUnit.MONTHS.between(dataAdmissao, dataDemissao);

        // Avança a data de admissão pelos meses completos para verificar dias restantes
        // Exemplo: 15/01 + 2 meses = 15/03
        LocalDate dataAposMeses = dataAdmissao.plusMonths(mesesCompletos);

        // Calcula quantos dias adicionais existem após os meses completos
        // Exemplo: de 15/03 a 20/03 = 5 dias
        long diasAdicionais = ChronoUnit.DAYS.between(dataAposMeses, dataDemissao);

        // Aplica a regra dos 15 dias: se trabalhou 15+ dias, conta como mês completo
        if (diasAdicionais >= DIAS_MINIMOS_MES_PROPORCIONAL) {
            mesesCompletos++;
        }

        return BigDecimal.valueOf(mesesCompletos);
    }
}