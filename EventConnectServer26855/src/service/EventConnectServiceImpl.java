package service;

import dao.BookingDAO;
import dao.EventDAO;
import dao.UserDAO;
import dao.VendorDAO;
import model.Booking;
import model.Event;
import model.User;
import model.Vendor;
import notification.OTPService;
import rmi.EventConnectService;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class EventConnectServiceImpl extends UnicastRemoteObject implements EventConnectService {

    private final UserDAO userDAO = new UserDAO();
    private final VendorDAO vendorDAO = new VendorDAO();
    private final EventDAO eventDAO = new EventDAO();
    private final BookingDAO bookingDAO = new BookingDAO();
    private final OTPService otpService = new OTPService();

    public EventConnectServiceImpl() throws RemoteException {
        super();
    }

    // ── Auth ──────────────────────────────────────────────────────────────────

    @Override
    public User register(String name, String email, String password, String role) throws RemoteException {
        // Business validation
        if (name == null || name.trim().isEmpty())
            throw new RemoteException("Name is required.");
        if (email == null || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$"))
            throw new RemoteException("Invalid email format.");
        if (password == null || password.length() < 6)
            throw new RemoteException("Password must be at least 6 characters.");
        if (role == null || (!role.equals("VENDOR") && !role.equals("PLANNER")))
            throw new RemoteException("Role must be VENDOR or PLANNER.");

        if (userDAO.findByEmail(email) != null)
            throw new RemoteException("Email already registered.");

        User user = new User(name.trim(), email.trim().toLowerCase(), password, User.Role.valueOf(role));
        return userDAO.save(user);
    }

    @Override
    public User login(String email, String password) throws RemoteException {
        if (email == null || email.trim().isEmpty())
            throw new RemoteException("Email is required.");
        if (password == null || password.trim().isEmpty())
            throw new RemoteException("Password is required.");

        User user = userDAO.findByEmail(email.trim().toLowerCase());
        if (user == null || !user.getPassword().equals(password))
            throw new RemoteException("Invalid email or password.");

        return user;
    }

    @Override
    public String generateOTP(String email) throws RemoteException {
        User user = userDAO.findByEmail(email);
        if (user == null) throw new RemoteException("User not found.");
        String otp = otpService.generateOTP();
        user.setOtpCode(otp);
        user.setOtpVerified(false);
        userDAO.update(user);
        otpService.sendOTP(email, otp);
        return otp;
    }

    @Override
    public boolean verifyOTP(String email, String otp) throws RemoteException {
        User user = userDAO.findByEmail(email);
        if (user == null) throw new RemoteException("User not found.");
        if (user.getOtpCode() != null && user.getOtpCode().equals(otp)) {
            user.setOtpVerified(true);
            userDAO.update(user);
            return true;
        }
        return false;
    }

    // ── Vendor CRUD ───────────────────────────────────────────────────────────

    @Override
    public Vendor createVendor(String businessName, String serviceType, double price,
                               String location, String description, Long userId) throws RemoteException {
        if (businessName == null || businessName.trim().isEmpty())
            throw new RemoteException("Business name is required.");
        if (serviceType == null || serviceType.trim().isEmpty())
            throw new RemoteException("Service type is required.");
        if (price <= 0)
            throw new RemoteException("Price must be greater than zero.");
        if (location == null || location.trim().isEmpty())
            throw new RemoteException("Location is required.");

        User user = userDAO.findById(userId);
        if (user == null) throw new RemoteException("User not found.");
        if (user.getRole() != User.Role.VENDOR)
            throw new RemoteException("Only users with VENDOR role can create a vendor profile.");
        if (vendorDAO.findByUserId(userId) != null)
            throw new RemoteException("Vendor profile already exists for this user.");

        Vendor vendor = new Vendor(businessName.trim(), serviceType.trim(), price,
                location.trim(), description, user);
        return vendorDAO.save(vendor);
    }

    @Override
    public Vendor getVendor(Long vendorId) throws RemoteException {
        Vendor vendor = vendorDAO.findById(vendorId);
        if (vendor == null) throw new RemoteException("Vendor not found.");
        return vendor;
    }

    @Override
    public Vendor updateVendor(Long vendorId, String businessName, String serviceType,
                               double price, String location, String description) throws RemoteException {
        Vendor vendor = vendorDAO.findById(vendorId);
        if (vendor == null) throw new RemoteException("Vendor not found.");
        if (price <= 0) throw new RemoteException("Price must be greater than zero.");

        vendor.setBusinessName(businessName.trim());
        vendor.setServiceType(serviceType.trim());
        vendor.setPrice(price);
        vendor.setLocation(location.trim());
        vendor.setDescription(description);
        return vendorDAO.update(vendor);
    }

    @Override
    public boolean deleteVendor(Long vendorId) throws RemoteException {
        return vendorDAO.delete(vendorId);
    }

    @Override
    public List<Vendor> getAllVendors() throws RemoteException {
        return vendorDAO.findAll();
    }

    @Override
    public Vendor getVendorByUserId(Long userId) throws RemoteException {
        return vendorDAO.findByUserId(userId);
    }

    // ── Event CRUD ────────────────────────────────────────────────────────────

    @Override
    public Event createEvent(String title, String eventType, String date,
                             double budget, String location, String description, Long plannerId) throws RemoteException {
        if (title == null || title.trim().isEmpty())
            throw new RemoteException("Event title is required.");
        if (budget <= 0)
            throw new RemoteException("Budget must be greater than zero.");
        if (location == null || location.trim().isEmpty())
            throw new RemoteException("Location is required.");

        User planner = userDAO.findById(plannerId);
        if (planner == null) throw new RemoteException("Planner not found.");
        if (planner.getRole() != User.Role.PLANNER)
            throw new RemoteException("Only PLANNER users can create events.");

        Date eventDate;
        try {
            eventDate = new SimpleDateFormat("yyyy-MM-dd").parse(date);
        } catch (Exception e) {
            throw new RemoteException("Invalid date format. Use yyyy-MM-dd.");
        }

        if (eventDate.before(new Date()))
            throw new RemoteException("Event date cannot be in the past.");

        Event.EventType type;
        try {
            type = Event.EventType.valueOf(eventType.toUpperCase());
        } catch (Exception e) {
            throw new RemoteException("Invalid event type.");
        }

        Event event = new Event(title.trim(), type, eventDate, budget, location.trim(), description, planner);
        return eventDAO.save(event);
    }

    @Override
    public Event getEvent(Long eventId) throws RemoteException {
        Event event = eventDAO.findById(eventId);
        if (event == null) throw new RemoteException("Event not found.");
        return event;
    }

    @Override
    public Event updateEvent(Long eventId, String title, String eventType,
                             String date, double budget, String location, String description) throws RemoteException {
        Event event = eventDAO.findById(eventId);
        if (event == null) throw new RemoteException("Event not found.");
        if (budget <= 0) throw new RemoteException("Budget must be greater than zero.");

        Date eventDate;
        try {
            eventDate = new SimpleDateFormat("yyyy-MM-dd").parse(date);
        } catch (Exception e) {
            throw new RemoteException("Invalid date format. Use yyyy-MM-dd.");
        }

        event.setTitle(title.trim());
        event.setEventType(Event.EventType.valueOf(eventType.toUpperCase()));
        event.setDate(eventDate);
        event.setBudget(budget);
        event.setLocation(location.trim());
        event.setDescription(description);
        return eventDAO.update(event);
    }

    @Override
    public boolean deleteEvent(Long eventId) throws RemoteException {
        return eventDAO.delete(eventId);
    }

    @Override
    public List<Event> getAllEvents() throws RemoteException {
        return eventDAO.findAll();
    }

    @Override
    public List<Event> getEventsByPlanner(Long plannerId) throws RemoteException {
        return eventDAO.findByPlanner(plannerId);
    }

    // ── Booking CRUD ──────────────────────────────────────────────────────────

    @Override
    public Booking createBooking(Long eventId, Long vendorId, double priceOffered, String message) throws RemoteException {
        if (priceOffered <= 0)
            throw new RemoteException("Price offered must be greater than zero.");

        Event event = eventDAO.findById(eventId);
        if (event == null) throw new RemoteException("Event not found.");

        Vendor vendor = vendorDAO.findById(vendorId);
        if (vendor == null) throw new RemoteException("Vendor not found.");
        if (!vendor.isAvailable())
            throw new RemoteException("Vendor is not available for booking.");

        List<Booking> existing = bookingDAO.findByEvent(eventId);
        for (Booking b : existing) {
            if (b.getVendor().getId().equals(vendorId) &&
                    b.getStatus() != Booking.BookingStatus.REJECTED &&
                    b.getStatus() != Booking.BookingStatus.CANCELLED)
                throw new RemoteException("This vendor is already booked for this event.");
        }

        Booking booking = new Booking(event, vendor, priceOffered, message);
        return bookingDAO.save(booking);
    }

    @Override
    public Booking getBooking(Long bookingId) throws RemoteException {
        Booking booking = bookingDAO.findById(bookingId);
        if (booking == null) throw new RemoteException("Booking not found.");
        return booking;
    }

    @Override
    public Booking updateBookingStatus(Long bookingId, String status) throws RemoteException {
        Booking booking = bookingDAO.findById(bookingId);
        if (booking == null) throw new RemoteException("Booking not found.");

        Booking.BookingStatus newStatus;
        try {
            newStatus = Booking.BookingStatus.valueOf(status.toUpperCase());
        } catch (Exception e) {
            throw new RemoteException("Invalid status. Use PENDING, ACCEPTED, REJECTED, or CANCELLED.");
        }

        booking.setStatus(newStatus);
        return bookingDAO.update(booking);
    }

    @Override
    public boolean deleteBooking(Long bookingId) throws RemoteException {
        return bookingDAO.delete(bookingId);
    }

    @Override
    public List<Booking> getAllBookings() throws RemoteException {
        return bookingDAO.findAll();
    }

    @Override
    public List<Booking> getBookingsByVendor(Long vendorId) throws RemoteException {
        return bookingDAO.findByVendor(vendorId);
    }

    @Override
    public List<Booking> getBookingsByEvent(Long eventId) throws RemoteException {
        return bookingDAO.findByEvent(eventId);
    }

    // ── Reports ───────────────────────────────────────────────────────────────

    @Override
    public List<Booking> getBookingReport() throws RemoteException {
        return bookingDAO.findAll();
    }

    @Override
    public List<Vendor> getVendorReport() throws RemoteException {
        return vendorDAO.findAll();
    }

    @Override
    public List<Event> getEventReport() throws RemoteException {
        return eventDAO.findAll();
    }
}
