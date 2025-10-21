/* 	Student name: Kha Anh Nguyen
 	Student ID: 103814796
	File name: Task1.java
	Purpose of the program: To produce a cinema booking system.
	
	Variables explanation: 
		i - index number/ 1st index of 2D array
		j - 2st index of 2D array
		k - additional index number 
	 	COLS: Number of columns in the seating chart (total 10 columns).
		ROWS: Number of rows in the seating chart (total 8 rows).
		seats: 2D array mocking a cinema design.
		tickets: Array holding all booked tickets.
    
*/
import java.util.Scanner;

class Ticket {
    private static int ticketCounter;
    private int ticketId;
    private int numberOfSeats;
    private String[] reservedSeats;
    static final int SEAT_PRICE = 15;
    
    public Ticket(int numberOfSeats, String[] reservedSeats) {
        this.ticketId = ++ticketCounter;
        this.numberOfSeats = numberOfSeats;
        this.reservedSeats = reservedSeats;
    }

    public int getTicketId() {
        return ticketId;
    }

    public int getNumberOfSeats() {
        return numberOfSeats;
    }

    public String[] getReservedSeats() {
        return reservedSeats;
    }
    
    public String toString() {
        return "Ticket: #" + getTicketId() 
        + ", Seats Booked: " + getNumberOfSeats()
        + ", Allocated Seat/s: " + reservedSeats[0] + " - " + reservedSeats[reservedSeats.length - 1] + ", Total Price: $" + getNumberOfSeats() * SEAT_PRICE;
    }
}

public class Task1 {
    static final int COLS = 10;
    static final int ROWS = 8;  
    private static final String EMPTY_SEAT = " [ ] ";
    private static final String BOOKED_SEAT = " [X] ";
   
    static String[][] seats = new String[ROWS][COLS]; 
    static Ticket[] tickets = new Ticket[80];
    static int ticketIndex = 0; 

    static {
        initializeSeats();
    }
    
    // Initialize seats - Display all seats to EMPTY_SEAT = " [ ] "
    static void initializeSeats() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                seats[i][j] = EMPTY_SEAT;
            }
        }
    }

    private static int getNumTickets(Scanner scanner) {
    	int numTickets;
        do { // Loop until a valid number of tickets is entered
            System.out.print("Please enter number of tickets to reserve (maximum 10 tickets): ");
            numTickets = scanner.nextInt();
            scanner.nextLine();

            if (numTickets > 10) {
                System.out.println("Sorry – Maximum 10 tickets can be reserved at a time.");
            } 
            else if (numTickets < 1) {
                System.out.println("Please enter a valid tickets number from 1 to 10");
            }
        } while (numTickets < 1 || numTickets > 10);
        return numTickets;
    }
 

    // 1 - Reserve tickets -  Private function but change to default to test
    static void reserveTickets(Scanner scanner) {
    	int numTickets = getNumTickets(scanner);
        int availableSeats = getAvailableSeats();
        
        if (availableSeats==0) {
            System.out.println("Sorry. Tickets sold out!");
            return;
        }
        else if (numTickets > availableSeats) {
            System.out.println("Sorry – Only " + availableSeats + " seats are available.");
            return;
        }
        
        boolean chooseSeat;
        do {
            chooseSeat = false;
            System.out.print("Do you wish the system to allocate the seats for you Y/N? ");
            char choice = scanner.nextLine().toUpperCase().charAt(0);

            if (choice == 'Y') {
                autoAssign(numTickets);
            } 
            else if (choice == 'N') {
            	chooseSeat = manualAssign(scanner, numTickets);
            } else {
                System.out.println("Invalid choice, please re-enter.");
                chooseSeat = true; 
            }
        } while (chooseSeat);
    }
    
    // Manual seat choice - Customers choose their own seats
    static boolean manualAssign(Scanner scanner, int numTickets) { 
        System.out.println("Enter the starting seat (A-H) and column (1-10) for your seats (i.e: D3):");
        String choosenSeat = scanner.nextLine(); 
        int row = choosenSeat.toUpperCase().charAt(0) - 'A'; // convert to row index
        int col = Integer.parseInt(choosenSeat.substring(1)) - 1; // convert to col index

        //System.out.println(row , col);
        if (row < 0 || row >= ROWS || col < 0 || col + numTickets > COLS) {
            System.out.println("Sorry, insufficient seats in the row. Please choose other seats.");
            return true; // Re-prompt for Y/N question
        }

        String[] reservedSeats = new String[numTickets];
        for (int y = 0; y < numTickets; y++) {
            if (seats[row][col + y].equals(EMPTY_SEAT)) {
                seats[row][col + y] = BOOKED_SEAT;
                reservedSeats[y] = (char) ('A' + row) + "" + (col + y + 1);
            } else {
                System.out.println("Sorry, no allocation can be made. Seats invalid or already taken.");
                return true;
            }
        }
        
        successBooking(numTickets, reservedSeats);
        return false; // Seats allocated successfully, no need to re-prompt
    }
    
    // AutoAssign choice - Program auto assign available seats
    static void autoAssign(int numTickets) {
        String[] reservedSeats = new String[numTickets];
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j <= COLS - numTickets; j++) { // Ensure we don't go out of range
                boolean adjoiningSeats = true;
                for (int k = 0; k < numTickets; k++) {
                    if (!seats[i][j + k].equals(EMPTY_SEAT)) {
                        adjoiningSeats = false; 
                        break;
                    }
                }
                if (adjoiningSeats) {
                    for (int k = 0; k < numTickets; k++) {
                        seats[i][j + k] = BOOKED_SEAT;
                        reservedSeats[k] = (char) ('A' + i) + "" + (j + k + 1);
                    }
                    successBooking(numTickets, reservedSeats);
                    return; 
                }
            }
        } //else
        System.out.println("Sorry, there are no more " + numTickets + " adjoining seats");
    }

    private static void successBooking(int numTickets, String[] reservedSeats) {
        tickets[ticketIndex++] = new Ticket(numTickets, reservedSeats);
        System.out.print("\nBooking successful! \n\t----------------------------------\n\tYour ticket number: #" + ticketIndex);
        if (numTickets == 1) {
            System.out.println("\n\tAllocated seat:     " + reservedSeats[0] + "\n\t----------------------------------");
        } else {
            System.out.println("\n\tSeats are allocated from " + reservedSeats[0] + " to " + reservedSeats[reservedSeats.length - 1] + "\n\t----------------------------------");
        }
        showCurrentAvailability();
    }

    
    // 2 - Display current seat availability
    private static void showCurrentAvailability() {
        System.out.println("Current Seat Availability: \n");
        System.out.println("\t     \\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\\SCREEN//////////////////////////");
        System.out.println("\t      1     2     3     4     5     6     7     8     9     10 ");
        char yLabel = 'A';
        for (int i = 0; i < ROWS; i++) {
            System.out.print("\t" + yLabel++ + "   ");
            for (int j = 0; j < COLS; j++) {
                System.out.print(seats[i][j] + " ");
            }
            System.out.println();
        }
    }

    
    // 3 - Show Count of availability
    static int getAvailableSeats() {
        int availableSeats = 0;
        for (String[] row : seats) {  	// Iterate each row in the seats[ ]
            for (String seat : row) {	// Iterate each seat in the current row
                if (seat.equals(EMPTY_SEAT)) {
                    availableSeats++;
                }
            }
        }
        return availableSeats;
    }

    
    // 4 - Search ticket by ID 
    static void searchTicket(Scanner scanner) {
        System.out.print("Enter ticket ID to search: ");
        int searchId = scanner.nextInt();
        scanner.nextLine();

        for (Ticket i : tickets) {
            if (i != null && i.getTicketId() == searchId) {
                System.out.println(i);
                return;
            }
        }
        System.out.println("Ticket not found.");
    }
    
    // 5 - Print All Tickets 
    private static void printAllTickets() {
        for (Ticket i : tickets) {
            if (i != null) {
                System.out.println(i);
            }
        }
    }
    
    // Menu
    private static void menu() {
        System.out.println("\n1 – Reserve Tickets \n2 – Show Current Availability \n3 – Show Count of Availability \n" 
        					+"4 – Search Ticket \n5 – Print All Tickets \n6 – Exit \nPlease enter your choice ");
    }

    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        showCurrentAvailability();

        while (true) {
            menu();
            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    reserveTickets(scanner);
                    break;
                case 2:
                    showCurrentAvailability();
                    break;
                case 3:
                	int availableSeats = getAvailableSeats();
                    System.out.println("Total available seats: " + availableSeats);
                    break;
                case 4:
                    searchTicket(scanner);
                    break;
                case 5:
                    printAllTickets();
                    break;
                case 6:
                    System.out.println("Thank you for visiting us. We hope to see you again!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}
