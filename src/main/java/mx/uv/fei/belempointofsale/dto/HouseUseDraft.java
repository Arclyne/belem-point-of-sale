package mx.uv.fei.belempointofsale.dto;

import java.time.LocalDateTime;
import java.util.List;


public record HouseUseDraft(LocalDateTime usedAt, List<HouseUseLineDraft> lines) {

    public HouseUseDraft {
        lines = List.copyOf(lines);
    }
}
