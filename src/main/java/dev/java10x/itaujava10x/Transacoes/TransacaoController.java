package dev.java10x.itaujava10x.Transacoes;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/transacao")
public class TransacaoController {

    private TransacaoService transacaoService;
    private  TransacaoRepository transacaoRepository;

    public TransacaoController(TransacaoService transacaoService, TransacaoRepository transacaoRepository) {
        this.transacaoService = transacaoService;
        this.transacaoRepository = transacaoRepository;
    }

    @PostMapping
    public ResponseEntity adicionar(@RequestBody TransacaoRequest transacaoRequest) {

        try {
            transacaoService.validarTransacao(transacaoRequest);
            transacaoRepository.salvarDados(transacaoRequest);
            log.info("Transação criada com sucesso: valor={}, dataHora={}",
                    transacaoRequest.getValor(), transacaoRequest.getDataHora());
            return ResponseEntity.status(HttpStatus.CREATED).build(); //build é quando quer passar body, sem build não quer passar boyd
        } catch (IllegalArgumentException exception) {
            log.error("Erro em uma ou mais validações: {}", exception.getMessage());
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
        } catch (Exception exception) {
            log.error("Erro inesperado ao criar transação", exception);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    @DeleteMapping
    public ResponseEntity deletar() {
        log.info("Apagando todas as transações");
        transacaoRepository.deletarDados();
        log.info("Todas as transações foram apagadas com sucesso");
        return ResponseEntity.status(HttpStatus.OK).build();
    }

}
