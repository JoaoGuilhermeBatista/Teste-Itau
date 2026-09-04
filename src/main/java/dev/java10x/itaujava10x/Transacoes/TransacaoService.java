package dev.java10x.itaujava10x.Transacoes;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.OffsetDateTime;


@Service
public class TransacaoService {



    public void validarTransacao(TransacaoRequest transacaoRequest) {

        if (transacaoRequest.getValor() == null) {
            throw new IllegalArgumentException(
                    "O valor da transação é obrigatório"
            );
        }

        if (transacaoRequest.getValor().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "O valor da transação deve ser maior do que zero"
            );
        }

        if (transacaoRequest.getDataHora() == null) {
            throw new IllegalArgumentException(
                    "A data/hora da transação é obrigatória"
            );
        }

        if (transacaoRequest.getDataHora().isAfter(OffsetDateTime.now()) ) {
            throw new IllegalArgumentException(
                    "A data/hora da transação não pode estar no futuro"
            );
        }
    }

}
