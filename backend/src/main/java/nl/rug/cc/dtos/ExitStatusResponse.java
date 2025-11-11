package nl.rug.cc.dtos;

public enum ExitStatusResponse {
    SUCCESS("SUCCESS"),
    FAILURE("FAILURE"),
    RUNNING("RUNNING"),
    PENDING("PENDING"),
    UNKNOWN("UNKNOWN"),
    TIMEOUT("TIMEOUT");

    private String value;

    ExitStatusResponse(String value) {
        this.value = value;
    }

    ExitStatusResponse(){}
}
