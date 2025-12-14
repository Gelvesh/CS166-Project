------------------------------------------------------------
-- Indexes for CS166 Phase 3 – Hotel DBProject
-- These indexes are designed specifically to improve the 
-- performance of the SQL queries implemented in DBProject.java
-- and DBProjectGUIAll.java.
------------------------------------------------------------

-------------------------------
-- Customer lookup by name
-------------------------------
-- Used in:
--   bookRoom
--   topKHighestPriceBookingsForACustomer
--   totalCostForCustomer
CREATE INDEX idx_customer_name
ON Customer (fName, lName);

-------------------------------
-- Booking lookups by hotel/date
-------------------------------
-- Used in:
--   numberOfAvailableRooms
--   numberOfBookedRooms
--   listHotelRoomBookingsForAWeek
--   topKHighestRoomPriceForADateRange
--   totalCostForCustomer
CREATE INDEX idx_booking_hotel_room_date
ON Booking (hotelID, roomNo, bookingDate);

-- Also helpful for price sorting queries:
CREATE INDEX idx_booking_price
ON Booking (price);

-------------------------------
-- Booking lookup by customer
-------------------------------
-- Used in:
--   topKHighestPriceBookingsForACustomer
--   totalCostForCustomer
CREATE INDEX idx_booking_customer
ON Booking (customer);

-------------------------------
-- Repair lookups by hotel, room, date
-------------------------------
-- Used in:
--   addRepair (FK check)
--   repairRequest
--   numberOfRepairsForEachRoomPerYear
--   listRepairsMade
--   topKMaintenanceCompany
CREATE INDEX idx_repair_hotel_room_date
ON Repair (hotelID, roomNo, repairDate);

-------------------------------
-- MaintenanceCompany name lookup
-------------------------------
-- Used in:
--   listRepairsMade
CREATE INDEX idx_company_name
ON MaintenanceCompany (name);

-------------------------------
-- Staff lookup by SSN, role, employerID
-------------------------------
-- Used in:
--   assignHouseCleaningToRoom
--   repairRequest (manager check)
CREATE INDEX idx_staff_ssn
ON Staff (SSN);

CREATE INDEX idx_staff_role_employer
ON Staff (role, employerID);