package util;

// Custom exception for business-rule violations (not database errors)
public class IrrigationException extends Exception {
    public IrrigationException(String message) {
        super(message);
    }
}