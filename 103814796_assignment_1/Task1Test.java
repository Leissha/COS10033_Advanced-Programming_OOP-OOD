/*	
		Student name: Kha Anh Nguyen
 		Student ID: 103814796
		File name: Task1.java
		Purpose of the program: To produce a cinema booking system.
 
		Test case functions explain:
 		1. AutoAssign: Checks if the system correctly auto-assigns seats and creates a ticket. 
 			- Invalid input: input tickets number more than 10. 
 			
  		2. ReserveTickets: Tests the reservation process with auto-assignment.
  			- Invalid input: input tickets number more than the number of the available seats. 
  			
		3. ManualReservation: Verifies the manual reservation of seats starting from a specified seat.
			- Invalid input: choose insufficient seats row. 

*/
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Scanner;

class Task1Test {


    @BeforeEach
    void setUp() {
        Task1.initializeSeats();
        Task1.ticketIndex = 0; // Reset ticket index before each test
    }
    
    @Test
    void testAutoAssign() {
        // Valid input: 3 tickets
        Task1.autoAssign(3);
        assertEquals(" [X] ", Task1.seats[0][0], "Seat A1 should be booked.");
        assertEquals(" [X] ", Task1.seats[0][1], "Seat A2 should be booked.");
        assertEquals(" [X] ", Task1.seats[0][2], "Seat A3 should be booked.");

        // Valid input: 2 more tickets
        Task1.autoAssign(2);
        assertEquals(2, Task1.ticketIndex, "Expected ticketIndex = 2 after booking.");
        assertEquals(" [X] ", Task1.seats[0][3], "Seat A4 should be booked.");
        assertEquals(" [X] ", Task1.seats[0][4], "Seat A5 should be booked.");

        // Invalid input: 12 tickets (exceeds the number of seats in a single row) 
        Task1.autoAssign(12);
        assertEquals(2, Task1.ticketIndex, "Expected ticketIndex to remain 2 after invalid booking.");
    }

    @Test
    void testReserveTickets() {
        // Valid input: User inputs 3 tickets and 'Y' for auto allocation
        Scanner scanner1 = new Scanner("3\nY\n");
        Task1.reserveTickets(scanner1);
        assertEquals(1, Task1.ticketIndex, "Expected ticketIndex to be 1 after booking.");
        assertEquals(3, Task1.tickets[0].getNumberOfSeats(), "Number of seats should be 3.");

        // Valid input: User inputs 2 tickets and 'N' for manual allocation starting at B1
        Scanner scanner2 = new Scanner("2\nN\nE1\n");
        Task1.reserveTickets(scanner2);
        String[] reservedSeats2 = Task1.tickets[1].getReservedSeats();
        assertNotNull(reservedSeats2, "Reserved seats should not be null.");
        assertEquals(2, reservedSeats2.length, "There should be 2 reserved seats.");
        assertEquals("E1", reservedSeats2[0], "First reserved seat should be E1.");
        assertEquals("E2", reservedSeats2[1], "Last reserved seat should be E2.");
        assertEquals(" [X] ", Task1.seats[4][0], "Seat E1 should be booked.");
        assertEquals(" [X] ", Task1.seats[4][1], "Seat E2 should be booked.");

        // Loop to make 70 seats (+5 seats from the functions above) unavailable.
        for (int i= 0; i<14;i++) {
        	 Scanner scanner3 = new Scanner("5\nY\n");
        	 Task1.reserveTickets(scanner3);
        }
        // Invalid Input: Reserve more than the available seats 
        Scanner scanner3 = new Scanner("6\nY\n");
        Task1.reserveTickets(scanner3);
        assertEquals(5, Task1.getAvailableSeats(), "Available seats should remain the same after invalid booking.");
    }

    @Test
    void testManualAssign() {
        // Valid input: 3 tickets, starting at A1
        Scanner scanner1 = new Scanner("A1\n");
        boolean result1 = Task1.manualAssign(scanner1, 3);
        assertFalse(result1, "Manual assignment should succeed.");
        assertEquals(1, Task1.ticketIndex, "Expected ticketIndex to be 1 after booking.");
        assertNotNull(Task1.tickets[0], "Ticket should not be null.");
        assertEquals(3, Task1.tickets[0].getNumberOfSeats(), "Number of seats should be 3.");

        // Valid input: 1 ticket, starting at A4
        Scanner scanner2 = new Scanner("A4\n");
        Task1.manualAssign(scanner2, 1);
        assertEquals(2, Task1.ticketIndex, "Expected ticketIndex to be 2 after booking.");
        assertNotNull(Task1.tickets[1], "Ticket should not be null.");
        assertEquals(1, Task1.tickets[1].getNumberOfSeats(), "Number of seats should be 1.");
        assertEquals(" [X] ", Task1.seats[0][3], "Seat A4 should be booked.");

        // Invalid input: 5 tickets, starting at A7 (insufficient seats)
        Scanner scanner3 = new Scanner("A7\n");
        boolean result3 = Task1.manualAssign(scanner3, 5);
        assertTrue(result3, "Manual assignment should fail due to insufficient seats.");
        assertEquals(2, Task1.ticketIndex, "Expected ticketIndex to remain 2 after invalid booking.");
    }
}
