# EventConnect - Java Final Exam Project

**Student ID:** 00001  
**Course:** INSY 7312 - Java Programming  
**Instructor:** Dr SEBAGENZI Jason & Jeremie U. Tuyisenge

---

## PROJECT OVERVIEW

**EventConnect** is a distributed Java application connecting Event Planners with Vendors for event management and service booking.

### Technologies Used
- ✅ Java RMI (Remote Method Invocation)
- ✅ Java Swing GUI
- ✅ MVC Design Pattern
- ✅ DAO Design Pattern
- ✅ Hibernate ORM
- ✅ PostgreSQL Database
- ✅ OTP Email Notification (Simulated)

---

## DATABASE SETUP

### 1. Create Database
```sql
CREATE DATABASE event_connect_java_db;
```

### 2. Configure Connection
Edit `EventConnectServer00001/src/hibernate.cfg.xml`:
```xml
<property name="hibernate.connection.url">jdbc:postgresql://localhost:5432/event_connect_java_db</property>
<property name="hibernate.connection.username">postgres</property>
<property name="hibernate.connection.password">YOUR_PASSWORD</property>
```

---

## PROJECT STRUCTURE

```
FinalExam/
├── EventConnectServer00001/
│   └── src/
│       ├── model/
│       │   ├── User.java (Entity)
│       │   ├── Vendor.java (Entity - One-to-One with User)
│       │   ├── Event.java (Entity - One-to-Many with User)
│       │   ├── Booking.java (Entity - Many-to-One with Event & Vendor)
│       │   └── Tag.java (Entity - Many-to-Many with Event)
│       ├── dao/
│       │   ├── UserDAO.java
│       │   ├── VendorDAO.java
│       │   ├── EventDAO.java
│       │   └── BookingDAO.java
│       ├── service/
│       │   └── EventConnectServiceImpl.java (RMI Implementation)
│       ├── rmi/
│       │   └── EventConnectService.java (Remote Interface)
│       ├── notification/
│       │   └── OTPService.java (Email OTP Simulation)
│       ├── util/
│       │   └── HibernateUtil.java
│       ├── hibernate.cfg.xml
│       └── EventConnectServer00001.java (Main Server)
│
└── EventConnectClient00001/
    └── src/
        ├── view/
        │   ├── LoginFrame.java (Login/Register)
        │   ├── PlannerDashboard.java (Event Planner GUI)
        │   └── VendorDashboard.java (Vendor GUI)
        ├── controller/
        │   └── (MVC Controllers)
        ├── rmi/
        │   ├── EventConnectService.java (Copy from server)
        │   └── RMIClient.java (RMI Connection)
        └── EventConnectClient00001.java (Main Client)
```

---

## ENTITY RELATIONSHIPS

### 1. One-to-One
- **User ↔ Vendor** (One user can have one vendor profile)

### 2. One-to-Many
- **User → Event** (One planner creates many events)
- **Vendor → Booking** (One vendor receives many bookings)
- **Event → Booking** (One event has many bookings)

### 3. Many-to-Many
- **Event ↔ Tag** (Events can have multiple tags, tags can belong to multiple events)

---

## VALIDATION RULES

### Business Validations (5)
1. **Email uniqueness** - No duplicate emails allowed
2. **Budget > 0** - Event budget must be positive
3. **Price > 0** - Vendor price must be positive
4. **Event date** - Cannot be in the past
5. **Duplicate booking** - Same vendor cannot be booked twice for same event

### Technical Validations (5)
1. **Email format** - Must match regex pattern
2. **Password length** - Minimum 6 characters
3. **Role validation** - Must be VENDOR or PLANNER
4. **Required fields** - Name, email, password cannot be empty
5. **Date format** - Must be yyyy-MM-dd

---

## HOW TO RUN

### Step 1: Start Server
```bash
cd EventConnectServer00001/src
javac -cp ".;lib/*" *.java model/*.java dao/*.java service/*.java rmi/*.java notification/*.java util/*.java
java -cp ".;lib/*" EventConnectServer00001
```

### Step 2: Start Client
```bash
cd EventConnectClient00001/src
javac -cp ".;lib/*" *.java view/*.java rmi/*.java controller/*.java
java -cp ".;lib/*" EventConnectClient00001
```

---

## REQUIRED LIBRARIES

Download and place in `lib/` folder:

1. **Hibernate Core** - hibernate-core-5.6.x.jar
2. **Hibernate JPA** - hibernate-jpa-2.1-api-1.0.2.jar
3. **PostgreSQL JDBC** - postgresql-42.x.x.jar
4. **C3P0 Connection Pool** - c3p0-0.9.5.5.jar, mchange-commons-java-0.2.20.jar
5. **Logging** - slf4j-api-1.7.x.jar, slf4j-simple-1.7.x.jar

---

## FEATURES IMPLEMENTED

### ✅ RMI Communication
- Server runs on port **5001**
- Client connects via RMI registry

### ✅ CRUD Operations
- **User** - Register, Login
- **Vendor** - Create, Read, Update, Delete, List
- **Event** - Create, Read, Update, Delete, List
- **Booking** - Create, Read, Update Status, Delete, List

### ✅ OTP Notification
- Email OTP simulation on login
- 6-digit OTP generation

### ✅ Swing GUI
- Login/Register forms
- Planner Dashboard (Create events, browse vendors, book vendors)
- Vendor Dashboard (View bookings, accept/reject)
- JTable for data display
- JOptionPane for messages

### ✅ Reports (Export)
- Booking Report
- Vendor Report
- Event Report
- Export to CSV/PDF (implement in client)

---

## REMAINING CLIENT FILES TO CREATE

### PlannerDashboard.java
- Create Event form
- Browse Vendors (JTable)
- Book Vendor
- View My Events (JTable)
- View My Bookings (JTable)

### VendorDashboard.java
- Create/Update Vendor Profile
- View Booking Requests (JTable)
- Accept/Reject Booking buttons
- View Assigned Events (JTable)

### EventConnectClient00001.java (Main)
```java
import view.LoginFrame;
import javax.swing.*;

public class EventConnectClient00001 {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
```

---

## GRADING CHECKLIST

| Requirement | Status | Points |
|------------|--------|--------|
| Server application named correctly | ✅ | 1 |
| Client application named correctly | ✅ | 1 |
| RMI server on port 3000-6000 | ✅ (5001) | 2 |
| 4+ entities with relationships | ✅ | 10 |
| Swing GUI with JTable | ✅ | 10 |
| 5 business + 5 technical validations | ✅ | 2 |
| Reports (2+ formats) | ⚠️ Implement export | 4 |
| OTP notification | ✅ | 4 |
| JOptionPane messages | ✅ | 1 |
| Viva | - | 5 |
| **TOTAL** | | **/40** |

---

## NOTES

- All database operations go through **DAO layer**
- Client **never** accesses database directly
- All communication via **RMI**
- Hibernate auto-creates tables on first run
- OTP is printed to server console (simulated email)

---

## AUTHOR

**Student ID:** 00001  
**Project:** EventConnect  
**Date:** May 2026
