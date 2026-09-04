package dev.java10x.itaujava10x.Transacoes;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransacaoRequest {
    @NotNull(message = "O valor da transação é obrigatório")
    @Positive(message = "O valor da transação deve ser igual ou maior que zero")
    private BigDecimal valor;
    private OffsetDateTime dataHora;


    public BigDecimal getValor() {
        return valor;
    }

    public OffsetDateTime getDataHora() {
        return dataHora;
    }
}
