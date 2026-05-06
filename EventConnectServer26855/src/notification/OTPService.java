package notification;

import java.util.Random;

public class OTPService {

    public String generateOTP() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

    public void sendOTP(String email, String otp) {
        // Simulated email OTP notification
        System.out.println("========================================");
        System.out.println("  [OTP NOTIFICATION - Email Simulation] ");
        System.out.println("  To: " + email);
        System.out.println("  Subject: EventConnect OTP Verification");
        System.out.println("  Your OTP code is: " + otp);
        System.out.println("  This code expires in 5 minutes.");
        System.out.println("========================================");
    }
}
