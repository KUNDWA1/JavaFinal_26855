package rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMIClient {

    private static final String HOST = "localhost";
    private static final int PORT = 5001;
    private static final String SERVICE_NAME = "EventConnectService";

    private static EventConnectService service;

    public static EventConnectService getService() {
        if (service == null) {
            try {
                Registry registry = LocateRegistry.getRegistry(HOST, PORT);
                service = (EventConnectService) registry.lookup(SERVICE_NAME);
            } catch (Exception e) {
                throw new RuntimeException("Cannot connect to server. Make sure the server is running on port " + PORT, e);
            }
        }
        return service;
    }
}
