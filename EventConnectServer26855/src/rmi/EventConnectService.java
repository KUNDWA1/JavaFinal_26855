package rmi;

import model.Booking;
import model.Event;
import model.User;
import model.Vendor;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface EventConnectService extends Remote {

    // ── Auth ──────────────────────────────────────────────
    User register(String name, String email, String password, String role) throws RemoteException;
    User login(String email, String password) throws RemoteException;
    String generateOTP(String email) throws RemoteException;
    boolean verifyOTP(String email, String otp) throws RemoteException;

    // ── Vendor CRUD ───────────────────────────────────────
    Vendor createVendor(String businessName, String serviceType, double price,
                        String location, String description, Long userId) throws RemoteException;
    Vendor getVendor(Long vendorId) throws RemoteException;
    Vendor updateVendor(Long vendorId, String businessName, String serviceType,
                        double price, String location, String description) throws RemoteException;
    boolean deleteVendor(Long vendorId) throws RemoteException;
    List<Vendor> getAllVendors() throws RemoteException;
    Vendor getVendorByUserId(Long userId) throws RemoteException;

    // ── Event CRUD ────────────────────────────────────────
    Event createEvent(String title, String eventType, String date,
                      double budget, String location, String description, Long plannerId) throws RemoteException;
    Event getEvent(Long eventId) throws RemoteException;
    Event updateEvent(Long eventId, String title, String eventType,
                      String date, double budget, String location, String description) throws RemoteException;
    boolean deleteEvent(Long eventId) throws RemoteException;
    List<Event> getAllEvents() throws RemoteException;
    List<Event> getEventsByPlanner(Long plannerId) throws RemoteException;

    // ── Booking CRUD ──────────────────────────────────────
    Booking createBooking(Long eventId, Long vendorId, double priceOffered, String message) throws RemoteException;
    Booking getBooking(Long bookingId) throws RemoteException;
    Booking updateBookingStatus(Long bookingId, String status) throws RemoteException;
    boolean deleteBooking(Long bookingId) throws RemoteException;
    List<Booking> getAllBookings() throws RemoteException;
    List<Booking> getBookingsByVendor(Long vendorId) throws RemoteException;
    List<Booking> getBookingsByEvent(Long eventId) throws RemoteException;

    // ── Reports ───────────────────────────────────────────
    List<Booking> getBookingReport() throws RemoteException;
    List<Vendor> getVendorReport() throws RemoteException;
    List<Event> getEventReport() throws RemoteException;
}
