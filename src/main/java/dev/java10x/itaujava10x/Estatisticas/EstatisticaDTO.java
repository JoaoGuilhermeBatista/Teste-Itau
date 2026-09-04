package dev.java10x.itaujava10x.Estatisticas;
import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class EstatisticaDTO {

    private final long count;
    private final double sum;
    private final double avg;
    private final double max;
    private final double min;


}
