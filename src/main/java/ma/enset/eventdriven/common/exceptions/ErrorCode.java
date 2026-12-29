package ma.enset.eventdriven.common.exceptions;

/** Transmis comme "details" des exceptions Axon : il survit au passage par Axon Server. */
public final class ErrorCode {

    public static final String BUSINESS_RULE = "BUSINESS_RULE";
    public static final String NOT_FOUND = "NOT_FOUND";

    private ErrorCode() {
    }
}
