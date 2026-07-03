package booking_system.exception;

public class BookingConflictException extends RuntimeException{
    public BookingConflictException(String message){
        super (message);
    }
}
