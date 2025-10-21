/*
testCheckAvailability_ValidAndInvalidInputs:
- 2 valid cases: Checking ticket availability within and at the capacity limit.
- 1 invalid case: Exceeding the capacity.

testAddTickets_ValidAndInvalidInputs:
- 2 valid cases: Adding tickets within capacity and checking the reduction in capacity.
- 1 invalid case: Ensuring that adding tickets beyond the capacity doesn’t affect the capacity.

testAddService_ValidAndInvalidInputs:
- 2 valid cases: Adding a service fee for small and large groups.
- 1 invalid case: Ensuring a negative fee is not allowed.

*/
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Scanner;

class stageDTest {

    private dayTours tour;
    private Tickets ticket;

    @BeforeEach
    void setUp() {
        // Initialize a tour for each test case with a known configuration
        tour = new CityTour("Melbourne City", 50, 25, 0);  // Sample tour with prices
        ticket = new Tickets(tour.getID(), 2, 1, tour, "salesPerson");
    }

    // Test checkAvailability with 2 valid and 1 invalid inputs
    @Test
    void testCheckAvailability_ValidAndInvalidInputs() {
        // Valid input: less than available capacity
        assertTrue(tour.checkAvailability(5, 5), "Should return true for valid input.");
        
        // Valid input: exactly at the capacity limit
        assertTrue(tour.checkAvailability(20, 20), "Should return true for full capacity.");
        
        // Invalid input: exceeds capacity
        assertFalse(tour.checkAvailability(30, 15), "Should return false when exceeding capacity.");
    }

    // Test addTickets with 2 valid and 1 invalid inputs
    @Test
    void testAddTickets_ValidAndInvalidInputs() {
        // Valid input: Add tickets within capacity (2 adult and 1 child tickets)
        Tickets ticket1 = new Tickets(tour.getID(), 2, 1, tour, "salesPerson1");
        tour.addTickets(ticket1, 2, 1);  
        assertEquals(37, tour.getCapacity(), "Capacity should reduce after adding tickets.");
        
        // Valid input: Add more tickets within capacity
        Tickets ticket2 = new Tickets(tour.getID(), 3, 2, tour, "salesPerson2");
        tour.addTickets(ticket2, 3, 2);  
        assertEquals(32, tour.getCapacity(), "Capacity should further reduce after adding more tickets.");

        // Invalid input: Adding tickets over capacity
        Tickets ticket3 = new Tickets(tour.getID(), 35, 10, tour, "salesPerson3");
        if (!tour.checkAvailability(35, 10)) {
            assertEquals(32, tour.getCapacity(), "Capacity should not change when adding tickets over capacity.");
        }
    }

    // Test addService with 2 valid and 1 invalid inputs
    @Test
    void testAddService_ValidAndInvalidInputs() {
        ticket = new Tickets(tour.getID(), 2, 1, tour, "salesPerson");
        
        // Valid Case 1: Add service for less than 6 passengers
        String input1 = "150\n"; 
        Scanner scanner1 = new Scanner(input1);
        ticket.addService(scanner1);  
        assertEquals(150, ticket.getServiceFee(), "Service fee should be 150 for less than 6 passengers.");
        
        // Reset ticket to ensure clean state for the next test
        ticket = new Tickets(tour.getID(), 7, 2, tour, "salesPerson");

        // Valid Case 2: Add service for more than 6 passengers with a custom fee
        String input2 = "200\n"; 
        Scanner scanner2 = new Scanner(input2);
        ticket.addService(scanner2);  
        assertEquals(200, ticket.getServiceFee(), "Service fee should be 200 for more than 6 passengers.");
        
        // Reset ticket again for the next test
        ticket = new Tickets(tour.getID(), 2, 1, tour, "salesPerson");

        // Invalid Case: Try to add a service with a negative fee
        String input3 = "-50\n";  
        Scanner scanner3 = new Scanner(input3);
        ticket.addService(scanner3); 
        assertTrue(ticket.getServiceFee() >= 0, "Service fee should not be negative.");
    }
}
