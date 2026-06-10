# 🏨 Hotel Management System
**Java Swing + AWT + JDBC**

---

## Features
| Module | Operations |
|--------|-----------|
| **Dashboard** | Live stats: total rooms, available, occupied, total bookings, revenue |
| **Rooms** | Add / Delete / Mark Available — colour-coded status |
| **Guests** | Add / Edit / Delete / Search by name or phone |
| **Bookings** | New booking (guest + room + dates → auto-calculates amount), Check-Out, Cancel |

---

## Quick Start

### Option A – SQLite (works out of the box, no server needed)
```bash
# Linux / macOS
chmod +x run.sh && ./run.sh

# Windows
run.bat
```

### Option B – Switch to MySQL
1. Create a MySQL database:
```sql
CREATE DATABASE hotel_db;
```
2. Open `src/hotel/Database.java` and update:
```java
private static final String URL  = "jdbc:mysql://localhost:3306/hotel_db";
private static final String USER = "root";
private static final String PASS = "yourpassword";
```
3. Download the MySQL JDBC connector (mysql-connector-j-8.x.x.jar) from https://dev.mysql.com/downloads/connector/j/
4. Place it next to `HotelMS.jar` and update `manifest.txt` Class-Path accordingly.
5. Recompile:
```bash
javac -cp mysql-connector-j-8.x.x.jar -d out src/hotel/*.java
jar cfm HotelMS.jar manifest.txt -C out .
```
6. Run as usual.

---

## Project Structure
```
hotel-mgmt/
├── HotelMS.jar          ← Runnable JAR (SQLite embedded)
├── sqlite-jdbc.jar      ← SQLite JDBC driver
├── run.sh               ← Linux/macOS launcher
├── run.bat              ← Windows launcher
├── hotel.db             ← Auto-created SQLite database on first run
└── src/hotel/
    ├── Database.java    ← Connection + schema init
    ├── RoomDAO.java     ← Room CRUD
    ├── GuestDAO.java    ← Guest CRUD + search
    ├── BookingDAO.java  ← Booking logic + stats
    ├── MainFrame.java   ← App entry point & window
    ├── DashboardPanel.java
    ├── RoomsPanel.java
    ├── GuestsPanel.java
    └── BookingsPanel.java
```

---

## Requirements
- Java 17+ (JRE is sufficient to **run**; JDK needed to **compile**)
- No external server required for SQLite mode
