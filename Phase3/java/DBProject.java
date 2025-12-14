/*
 * Template JAVA User Interface
 * =============================
 *
 * Database Management Systems
 * Department of Computer Science  &  Engineering
 * University of California - Riverside
 *
 * Target DBMS: 'Postgres'
 *
 */

import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class DBProject {

   // reference to physical database connection.
   Connection _connection = null; // package-visible so same class methods can use it

   // handling the keyboard inputs through a BufferedReader
   static BufferedReader in = new BufferedReader(
                                new InputStreamReader(System.in));

   /**
    * Creates a new instance of DBProject
    *
    * @param dbname  the Postgres database name
    * @param dbport  the Postgres port
    * @param user    the user name
    * @param passwd  the user password
    * @throws java.sql.SQLException when failed to make a connection.
    */
   public DBProject (String dbname, String dbport, String user, String passwd) throws SQLException {

      System.out.print("Connecting to database...");
      try{
         String url = "jdbc:postgresql://localhost:" + dbport + "/" + dbname;
         System.out.println ("Connection URL: " + url + "\n");
         this._connection = DriverManager.getConnection(url, user, passwd);
         System.out.println("Done");
      }catch (Exception e){
         System.err.println("Error - Unable to Connect to Database: " + e.getMessage() );
         System.out.println("Make sure you started postgres on this machine");
         System.exit(-1);
      }
   }

   /** Execute an update SQL statement (CREATE, INSERT, UPDATE, DELETE, DROP). */
   public void executeUpdate (String sql) throws SQLException {
      Statement stmt = this._connection.createStatement ();
      stmt.executeUpdate (sql);
      stmt.close ();
   }

   /** Execute a SELECT and print results to stdout. Returns number of rows. */
   public int executeQuery (String query) throws SQLException {
      Statement stmt = this._connection.createStatement ();
      ResultSet rs = stmt.executeQuery (query);
      ResultSetMetaData rsmd = rs.getMetaData ();
      int numCol = rsmd.getColumnCount ();
      int rowCount = 0;

      boolean outputHeader = true;
      while (rs.next()){
         if(outputHeader){
            for(int i = 1; i <= numCol; i++){
               System.out.print(rsmd.getColumnName(i) + "\t");
            }
            System.out.println();
            outputHeader = false;
         }
         for (int i=1; i<=numCol; ++i)
            System.out.print (rs.getString (i) + "\t");
         System.out.println ();
         ++rowCount;
      }
      stmt.close ();
      return rowCount;
   }

   /** Helper for GUI: run SELECT and return as string with header + "Rows: n". */
   public String executeQueryAndReturnResult(String query) throws SQLException {
      Statement stmt = this._connection.createStatement();
      ResultSet rs = stmt.executeQuery(query);
      ResultSetMetaData rsmd = rs.getMetaData();
      int numCol = rsmd.getColumnCount();

      StringBuilder sb = new StringBuilder();

      // header
      for (int i = 1; i <= numCol; i++) {
         sb.append(rsmd.getColumnName(i));
         if (i < numCol) sb.append("\t");
      }
      sb.append("\n");

      int rowCount = 0;
      while (rs.next()) {
         for (int i = 1; i <= numCol; i++) {
            sb.append(rs.getString(i));
            if (i < numCol) sb.append("\t");
         }
         sb.append("\n");
         rowCount++;
      }
      sb.append("\nRows: ").append(rowCount).append("\n");

      stmt.close();
      return sb.toString();
   }

   /** Close connection. */
   public void cleanup(){
      try{
         if (this._connection != null){
            this._connection.close ();
         }
      }catch (SQLException e){
         // ignored.
      }
   }

   // ---------- small helpers used in CLI & GUI ----------

   /** Escape single quotes for SQL string literals. */
   public static String escapeQuote(String s) {
      if (s == null) return null;
      return s.replace("'", "''");
   }

   /** Normalize gender to enum literals Male/Female/Other, or null if invalid. */
   public static String normalizeGender(String g) {
      if (g == null) return null;
      g = g.trim();
      if (g.equalsIgnoreCase("Male")) return "Male";
      if (g.equalsIgnoreCase("Female")) return "Female";
      if (g.equalsIgnoreCase("Other")) return "Other";
      return null;
   }

   // ---------- main (text menu version) ----------

   public static void main (String[] args) {
      if (args.length != 3) {
         System.err.println (
            "Usage: " +
            "java [-classpath <classpath>] " +
            DBProject.class.getName () +
            " <dbname> <port> <user>");
         return;
      }

      Greeting();
      DBProject esql = null;
      try{
         Class.forName ("org.postgresql.Driver").newInstance ();
         String dbname = args[0];
         String dbport = args[1];
         String user = args[2];
         esql = new DBProject (dbname, dbport, user, "postgresPassword");

         boolean keepon = true;
         while(keepon) {
            System.out.println("MAIN MENU");
            System.out.println("---------");
            System.out.println("1. Add new customer");
            System.out.println("2. Add new room");
            System.out.println("3. Add new maintenance company");
            System.out.println("4. Add new repair");
            System.out.println("5. Add new Booking");
            System.out.println("6. Assign house cleaning staff to a room");
            System.out.println("7. Raise a repair request");
            System.out.println("8. Get number of available rooms");
            System.out.println("9. Get number of booked rooms");
            System.out.println("10. Get hotel bookings for a week");
            System.out.println("11. Get top k rooms with highest price for a date range");
            System.out.println("12. Get top k highest booking price for a customer");
            System.out.println("13. Get customer total cost occurred for a give date range");
            System.out.println("14. List the repairs made by maintenance company");
            System.out.println("15. Get top k maintenance companies based on repair count");
            System.out.println("16. Get number of repairs occurred per year for a given hotel room");
            System.out.println("17. < EXIT");

            switch (readChoice()){
               case 1: addCustomer(esql); break;
               case 2: addRoom(esql); break;
               case 3: addMaintenanceCompany(esql); break;
               case 4: addRepair(esql); break;
               case 5: bookRoom(esql); break;
               case 6: assignHouseCleaningToRoom(esql); break;
               case 7: repairRequest(esql); break;
               case 8: numberOfAvailableRooms(esql); break;
               case 9: numberOfBookedRooms(esql); break;
               case 10: listHotelRoomBookingsForAWeek(esql); break;
               case 11: topKHighestRoomPriceForADateRange(esql); break;
               case 12: topKHighestPriceBookingsForACustomer(esql); break;
               case 13: totalCostForCustomer(esql); break;
               case 14: listRepairsMade(esql); break;
               case 15: topKMaintenanceCompany(esql); break;
               case 16: numberOfRepairsForEachRoomPerYear(esql); break;
               case 17: keepon = false; break;
               default : System.out.println("Unrecognized choice!"); break;
            }
         }
      }catch(Exception e) {
         System.err.println (e.getMessage ());
      }finally{
         try{
            if(esql != null) {
               System.out.print("Disconnecting from database...");
               esql.cleanup ();
               System.out.println("Done\n\nBye !");
            }
         }catch (Exception e) {
            // ignored.
         }
      }
   }

   public static void Greeting(){
      System.out.println(
         "\n\n*******************************************************\n" +
         "              User Interface                           \n" +
         "*******************************************************\n");
   }

   public static int readChoice() {
      int input;
      do {
         System.out.print("Please make your choice: ");
         try {
            input = Integer.parseInt(in.readLine());
            break;
         }catch (Exception e) {
            System.out.println("Your input is invalid!");
         }
      }while (true);
      return input;
   }

   // ---------- 1. Add Customer ----------

   public static void addCustomer(DBProject esql){
      try {
         System.out.print("\tEnter first name: ");
         String fName = in.readLine();
         System.out.print("\tEnter last name: ");
         String lName = in.readLine();
         System.out.print("\tEnter address: ");
         String address = in.readLine();
         System.out.print("\tEnter phone number (digits only): ");
         String phNo = in.readLine();
         System.out.print("\tEnter DOB (YYYY-MM-DD): ");
         String dob = in.readLine();
         System.out.print("\tEnter gender (Male/Female/Other): ");
         String gender = in.readLine();

         String normGender = null;
         if (gender != null && !gender.trim().isEmpty()) {
            normGender = normalizeGender(gender);
            if (normGender == null) {
               System.out.println("Invalid gender. Must be Male, Female, or Other.");
               return;
            }
         }

         String query =
            "INSERT INTO Customer (customerID, fName, lName, address, phNo, DOB, gender) " +
            "VALUES ((SELECT COALESCE(MAX(customerID), 0) + 1 FROM Customer), " +
            "'" + escapeQuote(fName) + "', '" + escapeQuote(lName) + "', '" + escapeQuote(address) + "', " +
            (phNo == null || phNo.trim().isEmpty() ? "NULL" : phNo) + ", " +
            (dob == null || dob.trim().isEmpty() ? "NULL" : "'" + dob + "'") + ", " +
            (normGender == null ? "NULL" : "'" + normGender + "'") + ");";

         esql.executeUpdate(query);
         System.out.println("Customer successfully added!");
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   // ---------- 2. Add Room ----------

   public static void addRoom(DBProject esql){
      try {
         System.out.print("\tEnter hotelID: ");
         String hotelID = in.readLine();
         System.out.print("\tEnter room number: ");
         String roomNo = in.readLine();
         System.out.print("\tEnter room type (e.g. Single/Double/Suite): ");
         String roomType = in.readLine();

         String query =
            "INSERT INTO Room (hotelID, roomNo, roomType) " +
            "VALUES (" + hotelID + ", " + roomNo + ", '" + escapeQuote(roomType) + "');";

         esql.executeUpdate(query);
         System.out.println("Room successfully added!");
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   // ---------- 3. Add Maintenance Company ----------

   public static void addMaintenanceCompany(DBProject esql){
      try {
         System.out.print("\tEnter company name: ");
         String name = in.readLine();
         System.out.print("\tEnter address: ");
         String address = in.readLine();
         System.out.print("\tIs the company certified? (true/false): ");
         String isCertified = in.readLine();

         String query =
            "INSERT INTO MaintenanceCompany (cmpID, name, address, isCertified) " +
            "VALUES ((SELECT COALESCE(MAX(cmpID), 0) + 1 FROM MaintenanceCompany), " +
            "'" + escapeQuote(name) + "', '" + escapeQuote(address) + "', " + isCertified + ");";

         esql.executeUpdate(query);
         System.out.println("Maintenance company successfully added!");
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   // ---------- 4. Add Repair (with certified company check) ----------

   public static void addRepair(DBProject esql){
      try {
         System.out.print("\tEnter hotelID: ");
         String hotelID = in.readLine();
         System.out.print("\tEnter room number: ");
         String roomNo = in.readLine();
         System.out.print("\tEnter maintenance company ID: ");
         String mCompany = in.readLine();
         System.out.print("\tEnter repair date (YYYY-MM-DD): ");
         String repairDate = in.readLine();
         System.out.print("\tEnter repair description: ");
         String description = in.readLine();
         System.out.print("\tEnter repair type (e.g. Plumbing/Electric/etc.): ");
         String repairType = in.readLine();

         // Check that company exists and is certified
         String checkQ =
            "SELECT cmpID FROM MaintenanceCompany " +
            "WHERE cmpID = " + mCompany + " AND isCertified = TRUE;";
         Statement stmt = esql._connection.createStatement();
         ResultSet rs = stmt.executeQuery(checkQ);
         if (!rs.next()) {
            System.out.println("Maintenance company must exist and be certified.");
            rs.close();
            stmt.close();
            return;
         }
         rs.close();
         stmt.close();

         String query =
            "INSERT INTO Repair (rID, hotelID, roomNo, mCompany, repairDate, description, repairType) " +
            "VALUES ((SELECT COALESCE(MAX(rID), 0) + 1 FROM Repair), " +
            hotelID + ", " + roomNo + ", " + mCompany + ", '" + repairDate + "', '" +
            escapeQuote(description) + "', '" + escapeQuote(repairType) + "');";

         esql.executeUpdate(query);
         System.out.println("Repair successfully added!");
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   // ---------- 5. Book Room ----------

   public static void bookRoom(DBProject esql){
      try {
         System.out.print("\tEnter hotelID: ");
         String hotelID = in.readLine();
         System.out.print("\tEnter room number: ");
         String roomNo = in.readLine();
         System.out.print("\tEnter customer first name: ");
         String fName = in.readLine();
         System.out.print("\tEnter customer last name: ");
         String lName = in.readLine();
         System.out.print("\tEnter booking date (YYYY-MM-DD): ");
         String bDate = in.readLine();
         System.out.print("\tEnter number of people: ");
         String noOfPeople = in.readLine();
         System.out.print("\tEnter price: ");
         String price = in.readLine();

         // Find the customer ID first
         String custQuery =
            "SELECT customerID FROM Customer WHERE fName = '" +
            escapeQuote(fName) + "' AND lName = '" + escapeQuote(lName) + "' LIMIT 1;";
         Statement stmt = esql._connection.createStatement();
         ResultSet rs = stmt.executeQuery(custQuery);
         if (!rs.next()) {
            System.out.println("No such customer found. Please add the customer first.");
            rs.close();
            stmt.close();
            return;
         }
         int customerID = rs.getInt(1);
         rs.close();
         stmt.close();

         String query =
            "INSERT INTO Booking (bID, customer, hotelID, roomNo, bookingDate, noOfPeople, price) " +
            "VALUES ((SELECT COALESCE(MAX(bID), 0) + 1 FROM Booking), " +
            customerID + ", " + hotelID + ", " + roomNo + ", '" + bDate + "', " +
            (noOfPeople == null || noOfPeople.trim().isEmpty() ? "NULL" : noOfPeople) + ", " +
            price + ");";

         esql.executeUpdate(query);
         System.out.println("Booking successfully created!");
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   // ---------- 6. Assign House Cleaning (with role/employer check) ----------

   public static void assignHouseCleaningToRoom(DBProject esql){
      try {
         System.out.print("\tEnter staff SSN: ");
         String staffSSN = in.readLine();
         System.out.print("\tEnter hotelID: ");
         String hotelID = in.readLine();
         System.out.print("\tEnter room number: ");
         String roomNo = in.readLine();

         // verify staff is HouseCleaning and employed by this hotel
         String staffCheckQ =
            "SELECT SSN FROM Staff " +
            "WHERE SSN = " + staffSSN +
            " AND employerID = " + hotelID +
            " AND role = 'HouseCleaning';";
         Statement stmt = esql._connection.createStatement();
         ResultSet rs = stmt.executeQuery(staffCheckQ);
         if (!rs.next()) {
            System.out.println("Staff must exist, be HouseCleaning, and employed by this hotel.");
            rs.close();
            stmt.close();
            return;
         }
         rs.close();
         stmt.close();

         String query =
            "INSERT INTO Assigned (asgID, staffID, hotelID, roomNo) " +
            "VALUES ((SELECT COALESCE(MAX(asgID), 0) + 1 FROM Assigned), " +
            staffSSN + ", " + hotelID + ", " + roomNo + ");";

         esql.executeUpdate(query);
         System.out.println("House cleaning staff successfully assigned to room!");
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   // ---------- 7. Repair Request ----------

   public static void repairRequest(DBProject esql){
      try {
         System.out.print("\tEnter hotelID: ");
         String hotelID = in.readLine();
         System.out.print("\tEnter manager SSN: ");
         String staffSSN = in.readLine();
         System.out.print("\tEnter room number: ");
         String roomNo = in.readLine();
         System.out.print("\tEnter repairID: ");
         String repairID = in.readLine();
         System.out.print("\tEnter request date (YYYY-MM-DD): ");
         String reqDate = in.readLine();
         System.out.print("\tEnter request description: ");
         String description = in.readLine();

         // Check that this SSN is the manager of this hotel
         String mgrCheckQ =
            "SELECT s.SSN FROM Staff s, Hotel h " +
            "WHERE s.SSN = " + staffSSN +
            " AND s.role = 'Manager' " +
            " AND h.hotelID = " + hotelID +
            " AND h.manager = s.SSN;";
         Statement stmt = esql._connection.createStatement();
         ResultSet rs = stmt.executeQuery(mgrCheckQ);
         if (!rs.next()) {
            System.out.println("The given SSN must belong to the manager of this hotel.");
            rs.close();
            stmt.close();
            return;
         }
         rs.close();
         stmt.close();

         // Verify repair exists
         String repairCheckQ = "SELECT rID FROM Repair WHERE rID = " + repairID + ";";
         Statement stmt2 = esql._connection.createStatement();
         ResultSet rs2 = stmt2.executeQuery(repairCheckQ);
         if (!rs2.next()) {
            System.out.println("Repair ID does not exist.");
            rs2.close();
            stmt2.close();
            return;
         }
         rs2.close();
         stmt2.close();

         String query =
            "INSERT INTO Request (reqID, managerID, repairID, requestDate, description) " +
            "VALUES ((SELECT COALESCE(MAX(reqID), 0) + 1 FROM Request), " +
            staffSSN + ", " + repairID + ", '" + reqDate + "', '" +
            escapeQuote(description) + "');";

         esql.executeUpdate(query);
         System.out.println("Repair request successfully created!");
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   // ---------- 8. Number of Available Rooms (by hotel + date) ----------

   public static void numberOfAvailableRooms(DBProject esql){
      try {
         System.out.print("\tEnter hotelID: ");
         String hotelID = in.readLine();
         System.out.print("\tEnter date (YYYY-MM-DD): ");
         String date = in.readLine();

         String query =
            "SELECT COUNT(*) AS available_rooms " +
            "FROM Room r " +
            "WHERE r.hotelID = " + hotelID + " " +
            "  AND NOT EXISTS ( " +
            "      SELECT 1 " +
            "      FROM Booking b " +
            "      WHERE b.hotelID = r.hotelID " +
            "        AND b.roomNo  = r.roomNo " +
            "        AND b.bookingDate = '" + date + "'::date " +
            "  );";

         esql.executeQuery(query);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   // ---------- 9. Number of Booked Rooms ----------

   public static void numberOfBookedRooms(DBProject esql){
      try {
         System.out.print("\tEnter hotelID: ");
         String hotelID = in.readLine();
         System.out.print("\tEnter date (YYYY-MM-DD): ");
         String date = in.readLine();

         String query =
            "SELECT COUNT(DISTINCT roomNo) AS booked_rooms " +
            "FROM Booking " +
            "WHERE hotelID = " + hotelID + " " +
            "  AND bookingDate = '" + date + "'::date;";

         esql.executeQuery(query);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   // ---------- 10. List Hotel Room Bookings For A Week (hotel-level) ----------

   public static void listHotelRoomBookingsForAWeek(DBProject esql){
      try {
         System.out.print("\tEnter hotelID: ");
         String hotelID = in.readLine();
         System.out.print("\tEnter start date (YYYY-MM-DD): ");
         String startDate = in.readLine();

         String query =
            "SELECT b.roomNo, b.bookingDate, b.price, c.fName, c.lName " +
            "FROM Booking b, Customer c " +
            "WHERE b.customer = c.customerID " +
            "  AND b.hotelID = " + hotelID + " " +
            "  AND b.bookingDate >= '" + startDate + "'::date " +
            "  AND b.bookingDate <  '" + startDate + "'::date + INTERVAL '7 days' " +
            "ORDER BY b.bookingDate, b.roomNo;";

         esql.executeQuery(query);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   // ---------- 11. Top K Highest Room Price For Date Range (by room) ----------

   public static void topKHighestRoomPriceForADateRange(DBProject esql){
      try {
         System.out.print("\tEnter start date (YYYY-MM-DD): ");
         String startDate = in.readLine();
         System.out.print("\tEnter end date (YYYY-MM-DD): ");
         String endDate = in.readLine();
         System.out.print("\tEnter K: ");
         String k = in.readLine();

         String query =
            "SELECT hotelID, roomNo, MAX(price) AS max_price " +
            "FROM Booking " +
            "WHERE bookingDate >= '" + startDate + "'::date " +
            "  AND bookingDate <= '" + endDate + "'::date " +
            "GROUP BY hotelID, roomNo " +
            "ORDER BY max_price DESC " +
            "LIMIT " + k + ";";

         esql.executeQuery(query);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   // ---------- 12. Top K Highest Price Bookings For A Customer ----------

   public static void topKHighestPriceBookingsForACustomer(DBProject esql){
      try {
         System.out.print("\tEnter customer first name: ");
         String fName = in.readLine();
         System.out.print("\tEnter customer last name: ");
         String lName = in.readLine();
         System.out.print("\tEnter K: ");
         String k = in.readLine();

         String query =
            "SELECT b.bID, b.hotelID, b.roomNo, b.bookingDate, b.price " +
            "FROM Booking b, Customer c " +
            "WHERE b.customer = c.customerID " +
            "  AND c.fName = '" + escapeQuote(fName) + "' " +
            "  AND c.lName = '" + escapeQuote(lName) + "' " +
            "ORDER BY b.price DESC " +
            "LIMIT " + k + ";";

         esql.executeQuery(query);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   // ---------- 13. Total Cost For Customer ----------

   public static void totalCostForCustomer(DBProject esql){
      try {
         System.out.print("\tEnter hotelID: ");
         String hotelID = in.readLine();
         System.out.print("\tEnter customer first name: ");
         String fName = in.readLine();
         System.out.print("\tEnter customer last name: ");
         String lName = in.readLine();
         System.out.print("\tEnter start date (YYYY-MM-DD): ");
         String startDate = in.readLine();
         System.out.print("\tEnter end date (YYYY-MM-DD): ");
         String endDate = in.readLine();

         String query =
            "SELECT SUM(b.price) AS total_cost " +
            "FROM Booking b, Customer c " +
            "WHERE b.customer = c.customerID " +
            "  AND b.hotelID = " + hotelID + " " +
            "  AND c.fName = '" + escapeQuote(fName) + "' " +
            "  AND c.lName = '" + escapeQuote(lName) + "' " +
            "  AND b.bookingDate >= '" + startDate + "'::date " +
            "  AND b.bookingDate <= '" + endDate + "'::date;";

         esql.executeQuery(query);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   // ---------- 14. List Repairs Made By Company ----------

   public static void listRepairsMade(DBProject esql){
      try {
         System.out.print("\tEnter maintenance company name: ");
         String name = in.readLine();

         String query =
            "SELECT r.rID, r.repairDate, r.repairType, r.hotelID, r.roomNo " +
            "FROM Repair r, MaintenanceCompany m " +
            "WHERE r.mCompany = m.cmpID " +
            "  AND m.name = '" + escapeQuote(name) + "' " +
            "ORDER BY r.repairDate DESC;";

         esql.executeQuery(query);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   // ---------- 15. Top K Maintenance Company ----------

   public static void topKMaintenanceCompany(DBProject esql){
      try {
         System.out.print("\tEnter K: ");
         String k = in.readLine();

         String query =
            "SELECT m.name, COUNT(*) AS repair_count " +
            "FROM MaintenanceCompany m, Repair r " +
            "WHERE r.mCompany = m.cmpID " +
            "GROUP BY m.name " +
            "ORDER BY repair_count DESC " +
            "LIMIT " + k + ";";

         esql.executeQuery(query);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

   // ---------- 16. Number of Repairs For Each Room Per Year ----------

   public static void numberOfRepairsForEachRoomPerYear(DBProject esql){
      try {
         System.out.print("\tEnter hotelID: ");
         String hotelID = in.readLine();
         System.out.print("\tEnter room number: ");
         String roomNo = in.readLine();

         String query =
            "SELECT EXTRACT(YEAR FROM repairDate) AS year, COUNT(*) AS repair_count " +
            "FROM Repair " +
            "WHERE hotelID = " + hotelID + " " +
            "  AND roomNo  = " + roomNo + " " +
            "GROUP BY year " +
            "ORDER BY year;";

         esql.executeQuery(query);
      } catch (Exception e) {
         System.err.println(e.getMessage());
      }
   }

}