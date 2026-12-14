package mx.uv.fei.belempointofsale.logic.scale;

import java.util.List;

import mx.uv.fei.belempointofsale.dataaccess.scale.ScaleRequest;


public enum ScaleProtocol {
    AUTOMATIC(List.of(ScaleRequest.LETTER_P, ScaleRequest.LETTER_W, ScaleRequest.ENQ, ScaleRequest.LISTEN)),
    LETTER_P(List.of(ScaleRequest.LETTER_P)),
    SENDS_ALONE(List.of(ScaleRequest.LISTEN)),
    LETTER_W(List.of(ScaleRequest.LETTER_W));

    private final List<ScaleRequest> candidates;

    ScaleProtocol(List<ScaleRequest> candidates) {
        this.candidates = candidates;
    }

    public List<ScaleRequest> candidates() {
        return candidates;
    }
}
