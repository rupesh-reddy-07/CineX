# CineX

CineX is a Java 21 console application for exploring a cinema schedule, booking seats, pre-ordering snacks, and tracking bookings and loyalty points. It runs with the JDK alone.

## Features

- Demo accounts, registration, login, and OTP-based password reset
- Six movies and sample showtimes at PVR Cinemas, AMB Cinemas, and Movie Max
- Today, tomorrow, and day-after-tomorrow bookings with a 30-minute booking cutoff
- Interactive seat maps with Lounger, Gold, and Platinum pricing at Rs. 200, Rs. 250, and Rs. 350
- Optional snack orders with a 10% pre-booking discount, loyalty redemption, and 5% demo GST
- Simulated card, UPI, and net banking payments, plus booking history and account details

Each movie is offered on the demo schedule. Seat availability starts with the capacity of the selected screen and updates as bookings are confirmed for that movie, date, screen, and time. The app keeps accounts, bookings, and loyalty balances in memory for the current run. OTPs are displayed in the console and payments are simulated with a 90% success rate. Use fictitious data, including a demo PIN for UPI.

## Run in Eclipse on Windows

1. Extract the ZIP. Use the extracted `CineX` folder that contains `.project` and `src`.
2. Install a **JDK 21** and **Eclipse IDE for Java Developers** with Java 21 support.
3. In Eclipse, go to **Window → Preferences → Java → Installed JREs**. Select **Add → Standard VM**, set **JRE home** to the JDK 21 installation directory, and click **Finish**.
4. Under **Java → Installed JREs → Execution Environments**, select **JavaSE-21** and check the JDK 21 installation. Click **Apply and Close**.
5. Go to **File → Import → General → Existing Projects into Workspace**. Choose the extracted folder as the root directory, select **CineX**, and click **Finish**.
6. In **Package Explorer**, open `src → cinex → Main.java`. Right-click it and choose **Run As → Java Application**.
7. Click inside the **Console** view and type your selection, then press Enter. If you already imported a project called CineX, import into a separate Eclipse workspace.

[Eclipse project import guide](https://help.eclipse.org/latest/topic/org.eclipse.platform.doc.user/tasks/tasks-importproject.htm) · [Eclipse JDK configuration](https://help.eclipse.org/latest/topic/org.eclipse.jdt.doc.user/tasks/task-add_new_jre.htm)

## Run from Windows Terminal

Open PowerShell in the project folder. Set `JAVA_HOME` to your JDK 21 directory or make its `bin` directory available on `PATH`.

```powershell
.\run.bat
```

Plain output is the default. Use `.\run.bat --ansi` in an ANSI-capable terminal for colors and animations. Password entry is visible in Eclipse and redirected input sessions. An interactive terminal with Java Console support masks it.

## Demo accounts

| Email | Password |
| --- | --- |
| `john@cinex.com` | `john123` |
| `admin@cinex.com` | `admin123` |

Choose **Login**, then **Book Movie Tickets**. Pick **Tomorrow** to try a show independently of the current time. In the seat map, enter a seat such as `A1` or a comma-separated list such as `A1,A2`. Use `CLEAR` to reset your selection, `DONE` to continue with fewer than the requested seats, or `CANCEL` to return to the main menu.

## Project layout

| Path | Responsibility |
| --- | --- |
| `src/cinex/Main.java` | Console menus and booking workflow |
| `src/cinex/data` | In-memory accounts, bookings, seats, and transactions |
| `src/cinex/model` | Domain models and screening identity |
| `src/cinex/multiplex` | Movie catalogue, cinemas, showtimes, seat maps, and snack inventory |
| `src/cinex/service` | Authentication, validation, billing, payment simulation, and time calculations |
| `src/cinex/ui` | Shared console input, formatting, and styling |
| `test/cinex/CineXChecks.java` | Dependency-free regression checks |

## Run the regression checks

```powershell
.\run.bat --test
```

The launcher compiles with Java 21, UTF-8, and all compiler warnings enabled. The checks cover account lookup, validation, billing, showtime cutoff, seat selection, screening isolation, and duplicate reservation handling. In Eclipse, you can also run `test → cinex → CineXChecks.java` as a Java application.
