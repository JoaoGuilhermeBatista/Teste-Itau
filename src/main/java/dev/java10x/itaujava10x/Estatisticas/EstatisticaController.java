package dev.java10x.itaujava10x.Estatisticas;

import dev.java10x.itaujava10x.Transacoes.TransacaoRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Slf4j
@RestController
@RequestMapping("/estatistica")
public class EstatisticaController {

    @Autowired
    private EstatisticasProperties estatisticasProperties;

    @Autowired
    private TransacaoRepository transacaoRepository;

    // Criar rota de estatistica e uma lógica para trabalhar com os dados

    @GetMapping
    public ResponseEntity estatistica() {

        // Log de requisição criado via Lombook
            log.info("Calculando estatísticas de transções nos útlimos {} segundos : ", estatisticasProperties.segundos());

        //Calcular quantas transacoes acontecem em N segundos
        try {

            final var horaInicial = OffsetDateTime.
                    now().
                    minusSeconds(estatisticasProperties.segundos());
            return ResponseEntity.ok(transacaoRepository.estatistica(horaInicial));
        } catch (Exception exception) {
            log.error("Erro ao calcular estatísitcas", exception);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }


    }

}
