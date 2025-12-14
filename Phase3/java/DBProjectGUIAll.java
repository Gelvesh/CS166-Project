import javax.swing.*;
import java.awt.*;

public class DBProjectGUIAll extends JFrame {

   private DBProject esql;
   private JTextArea output;

   public DBProjectGUIAll(String dbname, String dbport, String user) {
      super("Hotel DBProject Full GUI");

      try {
         String passwd = JOptionPane.showInputDialog(
                 this,
                 "Enter DB password (leave blank if none):",
                 "Database Login",
                 JOptionPane.QUESTION_MESSAGE
         );
         if (passwd == null) {
            passwd = "";
         }
         esql = new DBProject(dbname, dbport, user, passwd);
      } catch (Exception e) {
         JOptionPane.showMessageDialog(this,
                 "Failed to connect to DB:\n" + e.getMessage(),
                 "DB Error",
                 JOptionPane.ERROR_MESSAGE);
         System.exit(1);
      }

      setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      setSize(1000, 700);
      setLocationRelativeTo(null);
      setLayout(new BorderLayout());

      // Tabs for all 16 queries
      JTabbedPane tabs = new JTabbedPane();
      tabs.addTab("1. Add Customer", createAddCustomerPanel());
      tabs.addTab("2. Add Room", createAddRoomPanel());
      tabs.addTab("3. Add Maintenance Co", createAddMaintenanceCompanyPanel());
      tabs.addTab("4. Add Repair", createAddRepairPanel());
      tabs.addTab("5. Book Room", createBookRoomPanel());
      tabs.addTab("6. Assign Cleaning", createAssignCleaningPanel());
      tabs.addTab("7. Repair Request", createRepairRequestPanel());
      tabs.addTab("8. Available Rooms", createAvailableRoomsPanel());
      tabs.addTab("9. Booked Rooms", createBookedRoomsPanel());
      tabs.addTab("10. Room Bookings Week", createBookingsWeekPanel());
      tabs.addTab("11. Top K Room Price", createTopKRoomPricePanel());
      tabs.addTab("12. Top K Customer Bookings", createTopKCustomerBookingsPanel());
      tabs.addTab("13. Total Cost Customer", createTotalCostCustomerPanel());
      tabs.addTab("14. Repairs by Company", createRepairsByCompanyPanel());
      tabs.addTab("15. Top K Maint. Co", createTopKMaintCoPanel());
      tabs.addTab("16. Repairs per Year", createRepairsPerYearPanel());

      add(tabs, BorderLayout.CENTER);

      // Shared output area
      output = new JTextArea();
      output.setEditable(false);
      output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
      JScrollPane scroll = new JScrollPane(output);
      scroll.setPreferredSize(new Dimension(1000, 200));
      add(scroll, BorderLayout.SOUTH);
   }

   // ---------- helpers ----------

   private void appendOutput(String text) {
      output.append(text);
      output.setCaretPosition(output.getDocument().getLength());
   }

   private String escapeQuote(String s) {
      if (s == null) return null;
      return s.replace("'", "''");
   }

   private String normalizeGender(String g) {
      if (g == null) return null;
      g = g.trim();
      if (g.equalsIgnoreCase("Male")) return "Male";
      if (g.equalsIgnoreCase("Female")) return "Female";
      if (g.equalsIgnoreCase("Other")) return "Other";
      return null;
   }

   private JPanel newFormPanel() {
      JPanel p = new JPanel(new GridBagLayout());
      p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
      return p;
   }

   private GridBagConstraints gbc(int x, int y) {
      GridBagConstraints c = new GridBagConstraints();
      c.gridx = x;
      c.gridy = y;
      c.insets = new Insets(5, 5, 5, 5);
      c.fill = GridBagConstraints.HORIZONTAL;
      c.weightx = 1.0;
      return c;
   }

   private boolean isNumeric(String s) {
      if (s == null || s.isEmpty()) return false;
      try {
         Double.parseDouble(s);
         return true;
      } catch (NumberFormatException e) {
         return false;
      }
   }

   private boolean isInteger(String s) {
      if (s == null || s.isEmpty()) return false;
      try {
         Integer.parseInt(s);
         return true;
      } catch (NumberFormatException e) {
         return false;
      }
   }

   private boolean isBooleanStr(String s) {
      if (s == null) return false;
      return s.equalsIgnoreCase("true") || s.equalsIgnoreCase("false");
   }

   private boolean isValidDateLike(String s) {
      return s != null && s.matches("\\d{4}-\\d{2}-\\d{2}");
   }

   private boolean hasRows(String resultString) {
      if (resultString == null) return false;
      int idx = resultString.lastIndexOf("Rows:");
      if (idx == -1) return false;
      String tail = resultString.substring(idx + 5).trim();
      try {
         int n = Integer.parseInt(tail);
         return n > 0;
      } catch (NumberFormatException e) {
         return false;
      }
   }

   // ---------- 1. Add Customer ----------

   private JPanel createAddCustomerPanel() {
      JPanel panel = newFormPanel();

      JTextField fName = new JTextField(15);
      JTextField lName = new JTextField(15);
      JTextField addr = new JTextField(20);
      JTextField phone = new JTextField(15);
      JTextField dob = new JTextField(10);
      JTextField gender = new JTextField(10);

      int row = 0;
      panel.add(new JLabel("First Name:"), gbc(0, row));
      panel.add(fName, gbc(1, row++));
      panel.add(new JLabel("Last Name:"), gbc(0, row));
      panel.add(lName, gbc(1, row++));
      panel.add(new JLabel("Address:"), gbc(0, row));
      panel.add(addr, gbc(1, row++));
      panel.add(new JLabel("Phone (digits):"), gbc(0, row));
      panel.add(phone, gbc(1, row++));
      panel.add(new JLabel("DOB (YYYY-MM-DD):"), gbc(0, row));
      panel.add(dob, gbc(1, row++));
      panel.add(new JLabel("Gender (Male/Female/Other):"), gbc(0, row));
      panel.add(gender, gbc(1, row++));

      JButton btn = new JButton("Add Customer");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String fn = fName.getText().trim();
            String ln = lName.getText().trim();
            String ad = addr.getText().trim();
            String ph = phone.getText().trim();
            String d = dob.getText().trim();
            String g = gender.getText().trim();
            String normG = normalizeGender(g);

            if (fn.isEmpty() || ln.isEmpty()) {
               JOptionPane.showMessageDialog(this, "First and last name are required.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (!ph.isEmpty() && !isNumeric(ph)) {
               JOptionPane.showMessageDialog(this, "Phone must be numeric.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (!d.isEmpty() && !isValidDateLike(d)) {
               JOptionPane.showMessageDialog(this, "DOB must be in format YYYY-MM-DD.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (!g.isEmpty() && normG == null) {
               JOptionPane.showMessageDialog(this, "Gender must be Male, Female, or Other.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
              "INSERT INTO Customer (customerID, fName, lName, address, phNo, DOB, gender) " +
              "VALUES ((SELECT COALESCE(MAX(customerID), 0) + 1 FROM Customer), '" +
              escapeQuote(fn) + "', '" +
              escapeQuote(ln) + "', '" +
              escapeQuote(ad) + "', " +
              (ph.isEmpty() ? "NULL" : ph) + ", " +
              (d.isEmpty() ? "NULL" : "'" + d + "'") + ", " +
              (g.isEmpty() ? "NULL" : "'" + escapeQuote(normG) + "'") + ");";

            esql.executeUpdate(q);
            appendOutput("Customer added.\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- 2. Add Room ----------

   private JPanel createAddRoomPanel() {
      JPanel panel = newFormPanel();

      JTextField hotelID = new JTextField(10);
      JTextField roomNo = new JTextField(10);
      JTextField roomType = new JTextField(10);

      int row = 0;
      panel.add(new JLabel("Hotel ID:"), gbc(0, row));
      panel.add(hotelID, gbc(1, row++));
      panel.add(new JLabel("Room No:"), gbc(0, row));
      panel.add(roomNo, gbc(1, row++));
      panel.add(new JLabel("Room Type:"), gbc(0, row));
      panel.add(roomType, gbc(1, row++));

      JButton btn = new JButton("Add Room");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String h = hotelID.getText().trim();
            String r = roomNo.getText().trim();
            String rt = roomType.getText().trim();

            if (!isInteger(h) || !isInteger(r)) {
               JOptionPane.showMessageDialog(this, "Hotel ID and Room No must be integers.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (rt.isEmpty()) {
               JOptionPane.showMessageDialog(this, "Room Type is required.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
               "INSERT INTO Room (hotelID, roomNo, roomType) " +
               "VALUES (" + h + ", " + r + ", '" +
               escapeQuote(rt) + "');";

            esql.executeUpdate(q);
            appendOutput("Room added.\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- 3. Add Maintenance Company ----------

   private JPanel createAddMaintenanceCompanyPanel() {
      JPanel panel = newFormPanel();

      JTextField name = new JTextField(20);
      JTextField addr = new JTextField(20);
      JTextField cert = new JTextField(5); // true/false

      int row = 0;
      panel.add(new JLabel("Company Name:"), gbc(0, row));
      panel.add(name, gbc(1, row++));
      panel.add(new JLabel("Address:"), gbc(0, row));
      panel.add(addr, gbc(1, row++));
      panel.add(new JLabel("Is Certified (true/false):"), gbc(0, row));
      panel.add(cert, gbc(1, row++));

      JButton btn = new JButton("Add Maintenance Company");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String n = name.getText().trim();
            String a = addr.getText().trim();
            String ic = cert.getText().trim();

            if (n.isEmpty()) {
               JOptionPane.showMessageDialog(this, "Company name is required.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (!isBooleanStr(ic)) {
               JOptionPane.showMessageDialog(this, "Is Certified must be true or false.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
              "INSERT INTO MaintenanceCompany (cmpID, name, address, isCertified) " +
              "VALUES ((SELECT COALESCE(MAX(cmpID), 0) + 1 FROM MaintenanceCompany), '" +
              escapeQuote(n) + "', '" +
              escapeQuote(a) + "', " +
              ic.toLowerCase() + ");";

            esql.executeUpdate(q);
            appendOutput("Maintenance company added.\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- 4. Add Repair (with certified check) ----------

   private JPanel createAddRepairPanel() {
      JPanel panel = newFormPanel();

      JTextField hotelID = new JTextField(10);
      JTextField roomNo = new JTextField(10);
      JTextField mCompany = new JTextField(10);
      JTextField rDate = new JTextField(10);
      JTextField desc = new JTextField(20);
      JTextField rType = new JTextField(10);

      int row = 0;
      panel.add(new JLabel("Hotel ID:"), gbc(0, row));
      panel.add(hotelID, gbc(1, row++));
      panel.add(new JLabel("Room No:"), gbc(0, row));
      panel.add(roomNo, gbc(1, row++));
      panel.add(new JLabel("Maintenance Company ID:"), gbc(0, row));
      panel.add(mCompany, gbc(1, row++));
      panel.add(new JLabel("Repair Date (YYYY-MM-DD):"), gbc(0, row));
      panel.add(rDate, gbc(1, row++));
      panel.add(new JLabel("Description:"), gbc(0, row));
      panel.add(desc, gbc(1, row++));
      panel.add(new JLabel("Repair Type:"), gbc(0, row));
      panel.add(rType, gbc(1, row++));

      JButton btn = new JButton("Add Repair");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String h = hotelID.getText().trim();
            String r = roomNo.getText().trim();
            String mc = mCompany.getText().trim();
            String d = rDate.getText().trim();
            String de = desc.getText().trim();
            String rt = rType.getText().trim();

            if (!isInteger(h) || !isInteger(r) || !isInteger(mc)) {
               JOptionPane.showMessageDialog(this, "HotelID, RoomNo, and CompanyID must be integers.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (!isValidDateLike(d)) {
               JOptionPane.showMessageDialog(this, "Repair date must be in format YYYY-MM-DD.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            // check that company exists and is certified
            String checkQ =
               "SELECT cmpID FROM MaintenanceCompany " +
               "WHERE cmpID = " + mc + " AND isCertified = TRUE;";
            String checkRes = esql.executeQueryAndReturnResult(checkQ);
            if (!hasRows(checkRes)) {
               JOptionPane.showMessageDialog(this,
                       "Maintenance company must exist and be certified.",
                       "Business Rule Violation", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
              "INSERT INTO Repair (rID, hotelID, roomNo, mCompany, repairDate, description, repairType) " +
              "VALUES ((SELECT COALESCE(MAX(rID), 0) + 1 FROM Repair), " +
              h + ", " + r + ", " + mc + ", '" + d + "', '" +
              escapeQuote(de) + "', '" +
              escapeQuote(rt) + "');";

            esql.executeUpdate(q);
            appendOutput("Repair added.\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- 5. Book Room ----------

   private JPanel createBookRoomPanel() {
      JPanel panel = newFormPanel();

      JTextField hotelID = new JTextField(10);
      JTextField roomNo = new JTextField(10);
      JTextField fName = new JTextField(15);
      JTextField lName = new JTextField(15);
      JTextField bDate = new JTextField(10);
      JTextField numPeople = new JTextField(5);
      JTextField price = new JTextField(10);

      int row = 0;
      panel.add(new JLabel("Hotel ID:"), gbc(0, row));
      panel.add(hotelID, gbc(1, row++));
      panel.add(new JLabel("Room No:"), gbc(0, row));
      panel.add(roomNo, gbc(1, row++));
      panel.add(new JLabel("Customer First Name:"), gbc(0, row));
      panel.add(fName, gbc(1, row++));
      panel.add(new JLabel("Customer Last Name:"), gbc(0, row));
      panel.add(lName, gbc(1, row++));
      panel.add(new JLabel("Booking Date (YYYY-MM-DD):"), gbc(0, row));
      panel.add(bDate, gbc(1, row++));
      panel.add(new JLabel("Number of People:"), gbc(0, row));
      panel.add(numPeople, gbc(1, row++));
      panel.add(new JLabel("Price:"), gbc(0, row));
      panel.add(price, gbc(1, row++));

      JButton btn = new JButton("Create Booking");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String h = hotelID.getText().trim();
            String r = roomNo.getText().trim();
            String fn = fName.getText().trim();
            String ln = lName.getText().trim();
            String d = bDate.getText().trim();
            String np = numPeople.getText().trim();
            String pr = price.getText().trim();

            if (!isInteger(h) || !isInteger(r)) {
               JOptionPane.showMessageDialog(this, "HotelID and RoomNo must be integers.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (fn.isEmpty() || ln.isEmpty()) {
               JOptionPane.showMessageDialog(this, "Customer first/last name required.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (!isValidDateLike(d)) {
               JOptionPane.showMessageDialog(this, "Booking date must be in format YYYY-MM-DD.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (!np.isEmpty() && !isInteger(np)) {
               JOptionPane.showMessageDialog(this, "Number of people must be integer.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (!isNumeric(pr)) {
               JOptionPane.showMessageDialog(this, "Price must be numeric.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            // check that customer exists
            String custCheckQ =
               "SELECT customerID FROM Customer WHERE fName = '" +
               escapeQuote(fn) + "' AND lName = '" +
               escapeQuote(ln) + "';";
            String custRes = esql.executeQueryAndReturnResult(custCheckQ);
            if (!hasRows(custRes)) {
               JOptionPane.showMessageDialog(this,
                       "No customer found with that name. Add the customer first.",
                       "Not Found", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
              "INSERT INTO Booking (bID, customer, hotelID, roomNo, bookingDate, noOfPeople, price) " +
              "VALUES ((SELECT COALESCE(MAX(bID), 0) + 1 FROM Booking), " +
              "(SELECT customerID FROM Customer WHERE fName = '" +
              escapeQuote(fn) +
              "' AND lName = '" + escapeQuote(ln) +
              "' LIMIT 1), " +
              h + ", " + r + ", '" + d + "', " +
              (np.isEmpty() ? "NULL" : np) + ", " +
              pr + ");";

            esql.executeUpdate(q);
            appendOutput("Booking created.\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- 6. Assign House Cleaning ----------

   private JPanel createAssignCleaningPanel() {
      JPanel panel = newFormPanel();

      JTextField staffSSN = new JTextField(10);
      JTextField hotelID = new JTextField(10);
      JTextField roomNo = new JTextField(10);

      int row = 0;
      panel.add(new JLabel("Staff SSN:"), gbc(0, row));
      panel.add(staffSSN, gbc(1, row++));
      panel.add(new JLabel("Hotel ID:"), gbc(0, row));
      panel.add(hotelID, gbc(1, row++));
      panel.add(new JLabel("Room No:"), gbc(0, row));
      panel.add(roomNo, gbc(1, row++));

      JButton btn = new JButton("Assign House Cleaning");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String ssn = staffSSN.getText().trim();
            String h = hotelID.getText().trim();
            String r = roomNo.getText().trim();

            if (!isInteger(ssn) || !isInteger(h) || !isInteger(r)) {
               JOptionPane.showMessageDialog(this, "SSN, HotelID, and RoomNo must be integers.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            // verify staff is HouseCleaning and employed by this hotel
            String staffCheckQ =
               "SELECT SSN FROM Staff " +
               "WHERE SSN = " + ssn +
               " AND employerID = " + h +
               " AND role = 'HouseCleaning';";
            String staffRes = esql.executeQueryAndReturnResult(staffCheckQ);
            if (!hasRows(staffRes)) {
               JOptionPane.showMessageDialog(this,
                       "Staff must exist, be HouseCleaning, and be employed by this hotel.",
                       "Business Rule Violation", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
              "INSERT INTO Assigned (asgID, staffID, hotelID, roomNo) " +
              "VALUES ((SELECT COALESCE(MAX(asgID), 0) + 1 FROM Assigned), " +
              ssn + ", " + h + ", " + r + ");";

            esql.executeUpdate(q);
            appendOutput("House cleaning staff assigned.\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- 7. Repair Request ----------

   private JPanel createRepairRequestPanel() {
      JPanel panel = newFormPanel();

      JTextField hotelID = new JTextField(10);
      JTextField staffSSN = new JTextField(10);
      JTextField roomNo = new JTextField(10);
      JTextField repairID = new JTextField(10);
      JTextField reqDate = new JTextField(10);
      JTextField desc = new JTextField(20);

      int row = 0;
      panel.add(new JLabel("Hotel ID:"), gbc(0, row));
      panel.add(hotelID, gbc(1, row++));
      panel.add(new JLabel("Manager SSN (requesting):"), gbc(0, row));
      panel.add(staffSSN, gbc(1, row++));
      panel.add(new JLabel("Room No:"), gbc(0, row));
      panel.add(roomNo, gbc(1, row++));
      panel.add(new JLabel("Repair ID:"), gbc(0, row));
      panel.add(repairID, gbc(1, row++));
      panel.add(new JLabel("Request Date (YYYY-MM-DD):"), gbc(0, row));
      panel.add(reqDate, gbc(1, row++));
      panel.add(new JLabel("Description:"), gbc(0, row));
      panel.add(desc, gbc(1, row++));

      JButton btn = new JButton("Create Repair Request");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String h = hotelID.getText().trim();
            String ssn = staffSSN.getText().trim();
            String r = roomNo.getText().trim();
            String rid = repairID.getText().trim();
            String d = reqDate.getText().trim();
            String de = desc.getText().trim();

            if (!isInteger(h) || !isInteger(ssn) || !isInteger(rid)) {
               JOptionPane.showMessageDialog(this, "HotelID, SSN, and RepairID must be integers.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (!isValidDateLike(d)) {
               JOptionPane.showMessageDialog(this, "Request date must be in format YYYY-MM-DD.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            // check that this SSN is the manager of this hotel
            String mgrCheckQ =
              "SELECT s.SSN FROM Staff s, Hotel h " +
              "WHERE s.SSN = " + ssn +
              " AND s.role = 'Manager' " +
              " AND h.hotelID = " + h +
              " AND h.manager = s.SSN;";
            String mgrRes = esql.executeQueryAndReturnResult(mgrCheckQ);
            if (!hasRows(mgrRes)) {
               JOptionPane.showMessageDialog(this,
                       "Given SSN must belong to the manager of this hotel.",
                       "Business Rule Violation", JOptionPane.ERROR_MESSAGE);
               return;
            }

            // verify repair exists
            String repairCheckQ =
               "SELECT rID FROM Repair WHERE rID = " + rid + ";";
            String repairRes = esql.executeQueryAndReturnResult(repairCheckQ);
            if (!hasRows(repairRes)) {
               JOptionPane.showMessageDialog(this,
                       "Repair ID does not exist.",
                       "Not Found", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
              "INSERT INTO Request (reqID, managerID, repairID, requestDate, description) " +
              "VALUES ((SELECT COALESCE(MAX(reqID), 0) + 1 FROM Request), " +
              ssn + ", " + rid + ", '" + d + "', '" +
              escapeQuote(de) + "');";

            esql.executeUpdate(q);
            appendOutput("Repair request created.\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- 8. Number of Available Rooms ----------

   private JPanel createAvailableRoomsPanel() {
      JPanel panel = newFormPanel();

      JTextField hotelID = new JTextField(10);
      JTextField date = new JTextField(10);

      int row = 0;
      panel.add(new JLabel("Hotel ID:"), gbc(0, row));
      panel.add(hotelID, gbc(1, row++));
      panel.add(new JLabel("Date (YYYY-MM-DD):"), gbc(0, row));
      panel.add(date, gbc(1, row++));

      JButton btn = new JButton("Get Available Rooms");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String h = hotelID.getText().trim();
            String d = date.getText().trim();

            if (!isInteger(h)) {
               JOptionPane.showMessageDialog(this, "HotelID must be integer.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (!isValidDateLike(d)) {
               JOptionPane.showMessageDialog(this, "Date must be in format YYYY-MM-DD.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
              "SELECT COUNT(*) AS available_rooms " +
              "FROM Room r " +
              "WHERE r.hotelID = " + h + " " +
              "  AND NOT EXISTS ( " +
              "      SELECT 1 FROM Booking b " +
              "      WHERE b.hotelID = r.hotelID " +
              "        AND b.roomNo  = r.roomNo " +
              "        AND b.bookingDate = '" + d + "'::date" +
              "  );";

            String res = esql.executeQueryAndReturnResult(q);
            appendOutput(res + "\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- 9. Number of Booked Rooms ----------

   private JPanel createBookedRoomsPanel() {
      JPanel panel = newFormPanel();

      JTextField hotelID = new JTextField(10);
      JTextField date = new JTextField(10);

      int row = 0;
      panel.add(new JLabel("Hotel ID:"), gbc(0, row));
      panel.add(hotelID, gbc(1, row++));
      panel.add(new JLabel("Date (YYYY-MM-DD):"), gbc(0, row));
      panel.add(date, gbc(1, row++));

      JButton btn = new JButton("Get Booked Rooms");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String h = hotelID.getText().trim();
            String d = date.getText().trim();

            if (!isInteger(h)) {
               JOptionPane.showMessageDialog(this, "HotelID must be integer.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (!isValidDateLike(d)) {
               JOptionPane.showMessageDialog(this, "Date must be in format YYYY-MM-DD.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
              "SELECT COUNT(DISTINCT roomNo) AS booked_rooms " +
              "FROM Booking " +
              "WHERE hotelID = " + h + " " +
              "  AND bookingDate = '" + d + "'::date;";

            String res = esql.executeQueryAndReturnResult(q);
            appendOutput(res + "\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- 10. Bookings for a Week (hotel-level) ----------

   private JPanel createBookingsWeekPanel() {
      JPanel panel = newFormPanel();

      JTextField hotelID = new JTextField(10);
      JTextField startDate = new JTextField(10);

      int row = 0;
      panel.add(new JLabel("Hotel ID:"), gbc(0, row));
      panel.add(hotelID, gbc(1, row++));
      panel.add(new JLabel("Start Date (YYYY-MM-DD):"), gbc(0, row));
      panel.add(startDate, gbc(1, row++));

      JButton btn = new JButton("List Bookings for Week");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String h = hotelID.getText().trim();
            String d = startDate.getText().trim();

            if (!isInteger(h)) {
               JOptionPane.showMessageDialog(this, "HotelID must be integer.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (!isValidDateLike(d)) {
               JOptionPane.showMessageDialog(this, "Start date must be in format YYYY-MM-DD.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
              "SELECT b.roomNo, b.bookingDate, b.price, c.fName, c.lName " +
              "FROM Booking b, Customer c " +
              "WHERE b.customer = c.customerID " +
              "  AND b.hotelID = " + h + " " +
              "  AND b.bookingDate >= '" + d + "'::date " +
              "  AND b.bookingDate <  '" + d + "'::date + INTERVAL '7 days' " +
              "ORDER BY b.bookingDate, b.roomNo;";

            String res = esql.executeQueryAndReturnResult(q);
            appendOutput(res + "\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- 11. Top K Highest Room Price for Date Range (by room) ----------

   private JPanel createTopKRoomPricePanel() {
      JPanel panel = newFormPanel();

      JTextField startDate = new JTextField(10);
      JTextField endDate = new JTextField(10);
      JTextField kField = new JTextField(5);

      int row = 0;
      panel.add(new JLabel("Start Date (YYYY-MM-DD):"), gbc(0, row));
      panel.add(startDate, gbc(1, row++));
      panel.add(new JLabel("End Date (YYYY-MM-DD):"), gbc(0, row));
      panel.add(endDate, gbc(1, row++));
      panel.add(new JLabel("K:"), gbc(0, row));
      panel.add(kField, gbc(1, row++));

      JButton btn = new JButton("Get Top K Rooms by Price");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String sd = startDate.getText().trim();
            String ed = endDate.getText().trim();
            String k = kField.getText().trim();

            if (!isValidDateLike(sd) || !isValidDateLike(ed)) {
               JOptionPane.showMessageDialog(this, "Dates must be in format YYYY-MM-DD.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (!isInteger(k) || Integer.parseInt(k) <= 0) {
               JOptionPane.showMessageDialog(this, "K must be a positive integer.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
              "SELECT hotelID, roomNo, MAX(price) AS max_price " +
              "FROM Booking " +
              "WHERE bookingDate >= '" + sd + "'::date " +
              "  AND bookingDate <= '" + ed + "'::date " +
              "GROUP BY hotelID, roomNo " +
              "ORDER BY max_price DESC " +
              "LIMIT " + k + ";";

            String res = esql.executeQueryAndReturnResult(q);
            appendOutput(res + "\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- 12. Top K Highest Price Bookings for a Customer ----------

   private JPanel createTopKCustomerBookingsPanel() {
      JPanel panel = newFormPanel();

      JTextField fName = new JTextField(15);
      JTextField lName = new JTextField(15);
      JTextField kField = new JTextField(5);

      int row = 0;
      panel.add(new JLabel("Customer First Name:"), gbc(0, row));
      panel.add(fName, gbc(1, row++));
      panel.add(new JLabel("Customer Last Name:"), gbc(0, row));
      panel.add(lName, gbc(1, row++));
      panel.add(new JLabel("K:"), gbc(0, row));
      panel.add(kField, gbc(1, row++));

      JButton btn = new JButton("Get Top K Bookings");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String fn = fName.getText().trim();
            String ln = lName.getText().trim();
            String k = kField.getText().trim();

            if (fn.isEmpty() || ln.isEmpty()) {
               JOptionPane.showMessageDialog(this, "Customer first/last name required.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (!isInteger(k) || Integer.parseInt(k) <= 0) {
               JOptionPane.showMessageDialog(this, "K must be a positive integer.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
              "SELECT b.bID, b.hotelID, b.roomNo, b.bookingDate, b.price " +
              "FROM Booking b, Customer c " +
              "WHERE b.customer = c.customerID " +
              "  AND c.fName = '" + escapeQuote(fn) + "' " +
              "  AND c.lName = '" + escapeQuote(ln) + "' " +
              "ORDER BY b.price DESC " +
              "LIMIT " + k + ";";

            String res = esql.executeQueryAndReturnResult(q);
            appendOutput(res + "\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- 13. Total Cost for Customer ----------

   private JPanel createTotalCostCustomerPanel() {
      JPanel panel = newFormPanel();

      JTextField hotelID = new JTextField(10);
      JTextField fName = new JTextField(15);
      JTextField lName = new JTextField(15);
      JTextField startDate = new JTextField(10);
      JTextField endDate = new JTextField(10);

      int row = 0;
      panel.add(new JLabel("Hotel ID:"), gbc(0, row));
      panel.add(hotelID, gbc(1, row++));
      panel.add(new JLabel("Customer First Name:"), gbc(0, row));
      panel.add(fName, gbc(1, row++));
      panel.add(new JLabel("Customer Last Name:"), gbc(0, row));
      panel.add(lName, gbc(1, row++));
      panel.add(new JLabel("Start Date (YYYY-MM-DD):"), gbc(0, row));
      panel.add(startDate, gbc(1, row++));
      panel.add(new JLabel("End Date (YYYY-MM-DD):"), gbc(0, row));
      panel.add(endDate, gbc(1, row++));

      JButton btn = new JButton("Get Total Cost");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String h = hotelID.getText().trim();
            String fn = fName.getText().trim();
            String ln = lName.getText().trim();
            String sd = startDate.getText().trim();
            String ed = endDate.getText().trim();

            if (!isInteger(h)) {
               JOptionPane.showMessageDialog(this, "HotelID must be integer.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (fn.isEmpty() || ln.isEmpty()) {
               JOptionPane.showMessageDialog(this, "Customer first/last name required.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }
            if (!isValidDateLike(sd) || !isValidDateLike(ed)) {
               JOptionPane.showMessageDialog(this, "Dates must be in format YYYY-MM-DD.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
              "SELECT SUM(b.price) AS total_cost " +
              "FROM Booking b, Customer c " +
              "WHERE b.customer = c.customerID " +
              "  AND b.hotelID = " + h + " " +
              "  AND c.fName = '" + escapeQuote(fn) + "' " +
              "  AND c.lName = '" + escapeQuote(ln) + "' " +
              "  AND b.bookingDate >= '" + sd + "'::date " +
              "  AND b.bookingDate <= '" + ed + "'::date;";

            String res = esql.executeQueryAndReturnResult(q);
            appendOutput(res + "\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- 14. List Repairs Made by Company ----------

   private JPanel createRepairsByCompanyPanel() {
      JPanel panel = newFormPanel();

      JTextField name = new JTextField(20);

      int row = 0;
      panel.add(new JLabel("Maintenance Company Name:"), gbc(0, row));
      panel.add(name, gbc(1, row++));

      JButton btn = new JButton("List Repairs");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String n = name.getText().trim();
            if (n.isEmpty()) {
               JOptionPane.showMessageDialog(this, "Company name is required.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
              "SELECT r.rID, r.repairDate, r.repairType, r.hotelID, r.roomNo " +
              "FROM Repair r, MaintenanceCompany m " +
              "WHERE r.mCompany = m.cmpID " +
              "  AND m.name = '" + escapeQuote(n) + "' " +
              "ORDER BY r.repairDate DESC;";

            String res = esql.executeQueryAndReturnResult(q);
            appendOutput(res + "\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- 15. Top K Maintenance Company ----------

   private JPanel createTopKMaintCoPanel() {
      JPanel panel = newFormPanel();

      JTextField kField = new JTextField(5);

      int row = 0;
      panel.add(new JLabel("K:"), gbc(0, row));
      panel.add(kField, gbc(1, row++));

      JButton btn = new JButton("Get Top K Maint. Companies");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String k = kField.getText().trim();
            if (!isInteger(k) || Integer.parseInt(k) <= 0) {
               JOptionPane.showMessageDialog(this, "K must be a positive integer.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
              "SELECT m.name, COUNT(*) AS repair_count " +
              "FROM MaintenanceCompany m, Repair r " +
              "WHERE r.mCompany = m.cmpID " +
              "GROUP BY m.name " +
              "ORDER BY repair_count DESC " +
              "LIMIT " + k + ";";

            String res = esql.executeQueryAndReturnResult(q);
            appendOutput(res + "\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- 16. Number of Repairs per Year ----------

   private JPanel createRepairsPerYearPanel() {
      JPanel panel = newFormPanel();

      JTextField hotelID = new JTextField(10);
      JTextField roomNo = new JTextField(10);

      int row = 0;
      panel.add(new JLabel("Hotel ID:"), gbc(0, row));
      panel.add(hotelID, gbc(1, row++));
      panel.add(new JLabel("Room No:"), gbc(0, row));
      panel.add(roomNo, gbc(1, row++));

      JButton btn = new JButton("Get Repairs per Year");
      GridBagConstraints c = gbc(0, row);
      c.gridwidth = 2;
      panel.add(btn, c);

      btn.addActionListener(e -> {
         try {
            String h = hotelID.getText().trim();
            String r = roomNo.getText().trim();

            if (!isInteger(h) || !isInteger(r)) {
               JOptionPane.showMessageDialog(this, "HotelID and RoomNo must be integers.",
                       "Input Error", JOptionPane.ERROR_MESSAGE);
               return;
            }

            String q =
              "SELECT EXTRACT(YEAR FROM repairDate) AS year, COUNT(*) AS repair_count " +
              "FROM Repair " +
              "WHERE hotelID = " + h + " " +
              "  AND roomNo  = " + r + " " +
              "GROUP BY year " +
              "ORDER BY year;";

            String res = esql.executeQueryAndReturnResult(q);
            appendOutput(res + "\n");
         } catch (Exception ex) {
            appendOutput("Error: " + ex.getMessage() + "\n");
         }
      });

      return panel;
   }

   // ---------- GUI main ----------

   public static void main(String[] args) {
      if (args.length != 3) {
         System.err.println("Usage: java DBProjectGUIAll <dbname> <port> <user>");
         System.exit(1);
      }
      SwingUtilities.invokeLater(() -> {
         DBProjectGUIAll gui = new DBProjectGUIAll(args[0], args[1], args[2]);
         gui.setVisible(true);
      });
   }
}