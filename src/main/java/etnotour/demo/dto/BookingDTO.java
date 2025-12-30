package etnotour.demo.dto;

public class BookingDTO {
    private Long id;
    private String userEmail;
    private String tourTitle;
    private String bookingDate;
    private String status;

    public BookingDTO(Long id, String userEmail, String tourTitle, String bookingDate, String status) {
        this.id = id;
        this.userEmail = userEmail;
        this.tourTitle = tourTitle;
        this.bookingDate = bookingDate;
        this.status = status;
    }

    public Long getId() { return id; }
    public String getUserEmail() { return userEmail; }
    public String getTourTitle() { return tourTitle; }
    public String getBookingDate() { return bookingDate; }
    public String getStatus() { return status; }
}
