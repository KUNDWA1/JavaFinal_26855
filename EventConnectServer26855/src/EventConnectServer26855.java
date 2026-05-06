import rmi.EventConnectService;
import service.EventConnectServiceImpl;
import util.HibernateUtil;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class EventConnectServer26855 {

    private static final int PORT = 5001;
    private static final String SERVICE_NAME = "EventConnectService";

    public static void main(String[] args) {
        try {
            // Initialize Hibernate
            System.out.println("Initializing database connection...");
            HibernateUtil.getSessionFactory();
            System.out.println("Database connected successfully.");

            // Create RMI service
            EventConnectService service = new EventConnectServiceImpl();

            // Start RMI registry on port 5001
            Registry registry = LocateRegistry.createRegistry(PORT);
            registry.rebind(SERVICE_NAME, service);

            System.out.println("==========================================");
            System.out.println("  EventConnect Server Started!");
            System.out.println("  Port : " + PORT);
            System.out.println("  Service: " + SERVICE_NAME);
            System.out.println("  Status: RUNNING - Waiting for clients...");
            System.out.println("==========================================");

            // Keep server alive
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Shutting down server...");
                HibernateUtil.shutdown();
            }));

        } catch (Exception e) {
            System.err.println("Server failed to start: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
