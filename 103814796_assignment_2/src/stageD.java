/* 	Student name: Kha Anh Nguyen
 	Student ID: 103814796
	File name: stageD.java
	Purpose of the program: To produce a travel ticket booking system.
	Variables explanation: 
		saveFile/loadFile function: avoid code repetition with try {block} when the general function (<T> T) is called the file can be catch later
*/

import java.io.*;
import java.util.*;

abstract class dayTours implements Serializable { // Abstract base class for tours
    private static int tourCounter;
    private int tourID;
    private String Type;
    private int capacity;
    private String name;
    private int adultPrice;
    private int childPrice;
    private List<Tickets> tickets;

    public dayTours(String name, int adultPrice, int childPrice) {
        this.Type = null;
        this.tourID = ++tourCounter;
        this.capacity = 40;
        this.name = name;
        this.adultPrice = adultPrice;
        this.childPrice = childPrice;
        this.tickets = new ArrayList<>();
    }

    public String getType() { return this.Type; }
    public int getCapacity() { return this.capacity; }
    public int getID() { return this.tourID; }
    public String getName() { return this.name; }
    public int getAdultPrice() { return this.adultPrice; }
    public int getChildPrice() { return this.childPrice; }
    public List<Tickets> getTickets() { return tickets; }

    public void setType(String newType) { this.Type = newType; }
    public void setCapacity(int newCapacity) { this.capacity = newCapacity; }
    public void setTicket(Tickets newTicket) { this.tickets.add(newTicket); }

    public boolean checkAvailability(int adultTickets, int childTickets) {
        return getCapacity() >= (adultTickets + childTickets);
    }

    public void addTickets(Tickets ticket, int adultTickets, int childTickets) {
        int slotsTaken = adultTickets + childTickets;
        int updatedCapacity = getCapacity() - slotsTaken;
        
        setCapacity(updatedCapacity); 
        stageD.tourCapacity.put(this.getID(), updatedCapacity); // store reduce capacity
        setTicket(ticket); 										// Add the ticket to the tour's ticket list
    }
    
    public abstract boolean requiresInsurance();

    @Override
    public String toString() {
        return this.getID() + ": " + this.getName();
    }
}

// Class for handling tickets
class Tickets implements Serializable {
    private int tourID;
    private int adultTickets;
    private int childTickets;
    private int ticketId;
    private boolean status;
    dayTours tour;
    private int discount;
    private String location;
    private double total;
    private double serviceFee;
    private String salespersonName; // Added to store the name of the salesperson

    public Tickets(int tourID, int adultTickets, int childTickets, dayTours tour, String salespersonName) {
        this.tourID = tourID;
        this.adultTickets = adultTickets;
        this.childTickets = childTickets;
        this.tour = tour;
        this.salespersonName = salespersonName;
        this.status = true;
        this.discount = 0;
        this.ticketId = stageD.ticketCounter++;
        this.location = "";
        discount();
        totalPrice();
    }

    public int getTourId() { return this.tourID; }
    public int getTicketId() { return this.ticketId; }
    public int getAdultTickets() { return this.adultTickets; }
    public int getChildTickets() { return this.childTickets; }
    public boolean getStatus() { return this.status; }
    public int getDiscount() { return this.discount; }
    public String getLocation() { return this.location; }
    public String getSalespersonName() { return this.salespersonName; }
    public String getPickUp() { return (getLocation().equals("")) ? "" : getLocation(); }
    public double getTotal() { return this.total; }
    public double getServiceFee() { return this.serviceFee; }
    public dayTours getTour() { return this.tour; }

    public void setTicketId(int newId) { this.ticketId = newId; }
    public void setDiscount(int newDiscount) { this.discount = newDiscount; }
    public void setTotal(double newTotal) { this.total = newTotal; }
    public void addTotal(double addition) { this.total += addition; }

    public void setStatus() {
        this.status = false;
        int refundSlots = tour.getCapacity() + getAdultTickets() + getChildTickets();
        
        tour.setCapacity(refundSlots);
        stageD.tourCapacity.put(tour.getID(), refundSlots);
        this.total = getTotal()*0.25;
    }

    public void setServiceFee(double newServiceFee) {
        this.serviceFee = newServiceFee;
        setTotal(getTotal() + newServiceFee);
    }

    public void setLocation(String newLocation) {
        switch(newLocation) {
            case "1": this.location = "Travel Australia Office Melbourne CBD"; break;
            case "2": this.location = "Flinders Station"; break;
            case "3": this.location = "Southern Cross Station"; break;
            case "4": this.location = "Queen Victoria Market"; break;
            case "5": this.location = "Melbourne Museum"; break;
            default: this.location = "---"; break;
        }
    }

    public void addService(Scanner scanner) {
        if ((getAdultTickets() + getChildTickets()) < 6) {
            setServiceFee(150);
        } else {
            System.out.println("Enter service fee for more than 6 pax: ");
            double fee = scanner.nextDouble();
            scanner.nextLine();
            while(fee<0) {
            	System.out.println("Please enter a positive service fee: ");
            	fee = scanner.nextDouble();
                scanner.nextLine();
            }
            setServiceFee(fee);
        }
    }

    public void discount() {
        if ((getAdultTickets() == 1 && getChildTickets() == 1) || (getAdultTickets() == 2 && getChildTickets() == 1)) {
            setDiscount(10);
        } else if (getAdultTickets() + getChildTickets() >= 4) {
            setDiscount(15);
        }
    }

    public void checkInsurance(dayTours tour, int numberOfGuests, Scanner scanner) throws InsuranceRequiredException {
        if (tour.requiresInsurance()) {
            if (!((FlightTickets) this).applyInsurance(numberOfGuests, scanner)) {
                throw new InsuranceRequiredException("Overseas tour requires mandatory insurance.");
            }
        }
    }

    public void totalPrice() {
        double OGTotal = (tour.getAdultPrice() * getAdultTickets() + tour.getChildPrice() * getChildTickets());
        this.total = OGTotal * (100 - getDiscount()) / 100;
    }

    @Override
    public String toString() {
        String statusState = status ? "active" : "cancelled";
        String separator = "=============================================================================================================================\n";
        String separator2 = "----------------------------------------------------------------------------------------------------------------------------\n";
        
        // First section: Ticket ID, Tour Details, Adults, Children, Status
        String result = separator;
        
        result += String.format("%-10s || %-45s || %-10s || %-10s || %-10s || %-15s ||%n", "Ticket ID", "Tour Details", "Adults", "Children", "Status", "Sale Executive");
        result += String.format("%-10d || %-45s || %-10d || %-10d || %-10s || %-15s ||%n", getTicketId(), tour.getName(), getAdultTickets(), getChildTickets(), statusState, getSalespersonName());
        

        if (tour.getType().equalsIgnoreCase("A")) { 		// Type A: 							Print total, discount
            result += separator2;
            result += String.format("Total: %2s%-10.2f || Discount: %3d%-3s ||%n", "$", getTotal(), getDiscount(),"%");
        } else if (tour.getType().equalsIgnoreCase("B")) { 	// Type B: 							Print super(A) + pick up location
            result += separator2;
            result += String.format("Total: %2s%-10.2f || Discount: %3d%-3s || Boarding: %-15s ||   %n", "$", getTotal(), getDiscount(),"%", getLocation());
        } else if (this instanceof FlightTickets){ 		   	// FlightTickets (Type C or D): 	Print super (B) + other flight info 
            FlightTickets flightTicket = (FlightTickets) this;
            result += separator2;
            result += String.format("Total: %2s%-10.2f || Discount: %3d%-3s || Boarding: %-15s || Pick up fee: %2s%-8.2f || Insurance: %2s%-8.2f || %n", "$", getTotal(), getDiscount(),"%", flightTicket.getBoarding(), "$", getServiceFee(), "$", flightTicket.getPrice());
            
            result += separator2;  							// Third section: 					Print customer Details (only for FlightTickets)
            result += "Customer Details:\n";
            result += String.format("Customer ID || Contact Number  ||%n");
            for (int i = 1; i < flightTicket.getCustomerName().size(); i++) {
                result += String.format("%-11s || %-15s ||%n", flightTicket.getCustomerName().get(i), flightTicket.getContactNumber().get(i));
            }
        } 

        result += separator;
        return result;
    }
}

// City Tour class does not require insurance and cannot purchase it
class CityTour extends dayTours {
    private int duration;

    public CityTour(String name, int adultPrice, int childPrice, int duration) {
        super(name, adultPrice, childPrice);
        setType("A");
        this.duration = duration;
    }

    public boolean requiresInsurance() {
        return false;
    }
}

// Attractions class
class Attractions extends dayTours {
    private String meal;

    public Attractions(String name, int adultPrice, int childPrice, String meal) {
        super(name, adultPrice, childPrice);
        setType("B");
        this.meal = meal;
    }

    public boolean requiresInsurance() {
        return false;
    }
}

// Queensland tour class, insurance optional
class Queensland extends Attractions {
    private int days;

    public Queensland(String name, int adultPrice, int childPrice, String meal, int days) {
        super(name, adultPrice, childPrice, meal);
        setType("C");
        this.days = days;
    }

    public boolean requiresInsurance() {
        return false; // Optional insurance
    }
}

// International tour class, insurance mandatory
class International extends Attractions {
    private int days;

    public International(String name, int adultPrice, int childPrice, String meal, int days) {
        super(name, adultPrice, childPrice, meal);
        setType("D");
        this.days = days;
    }

    public boolean requiresInsurance() {
        return true;
    }
}

// FlightTickets class that implements insurance interface
class FlightTickets extends Tickets implements applyInsurance {
    private List<String> customerName;
    private List<String> contactNumber;
    private double price;
    private String boarding;

    public FlightTickets(int tourID, int adultTickets, int childTickets, dayTours tour, String salespersonName, String customerName, String contactNumber) {
        super(tourID, adultTickets, childTickets, tour, salespersonName);
        this.customerName = new ArrayList<>();
        this.contactNumber = new ArrayList<>();
        this.boarding = "";
        addCustomerDetails(customerName, contactNumber); // Add initial customer details
    }

    public List<String> getCustomerName() { return this.customerName; }
    public List<String> getContactNumber() { return this.contactNumber; }
    public double getPrice() { return this.price; }
    public String getBoarding() { return this.boarding; }

    public void addCustomerDetails(String name, String number) {
        this.customerName.add(name);
        this.contactNumber.add(number);
    }

    public void setBoarding(String newBoarding) {
        this.boarding = newBoarding;
    }

    public boolean applyInsurance(int numberOfGuests, Scanner scanner) {
        switch (numberOfGuests) {
            case 1: this.price = 200; break;
            case 2: this.price = 350; break;
            case 3: 
            case 4:
            case 5: this.price = 500; break;
            default: 
                System.out.println("Enter the insurance for more than 5 guests:");
                this.price = scanner.nextDouble();
                scanner.nextLine();
                while(this.price<0) {
                	System.out.println("Please enter a positive insurance fee: ");
                	this.price = scanner.nextDouble();
                    scanner.nextLine();
                }
        }
        System.out.println("The tour is being planned for " + numberOfGuests + " guest/s: \nThis requires insurance for: $" + this.price);
        addTotal(this.price);
        return true;
    }
}

// Customer class to store customer information
class Customers implements Serializable {
    private static int customerCounter = 1;
    private int customerId;
    private List<Tickets> tickets;

    public Customers(List<Tickets> tickets) {
        this.customerId = customerCounter++;
        this.tickets = tickets;
    }

    public List<Tickets> getTickets() { return tickets; }
    public int getCustomerId() { return this.customerId; }
    public static int getCustomerCounter() { return customerCounter; }
    
    public static void setCustomerCounter(int newCustomerCounter) { customerCounter = newCustomerCounter; }
    
    @Override
    public String toString() {
    	return "Customer ID: " + getCustomerId();
    }
}

// Custom exception for mandatory insurance
class InsuranceRequiredException extends Exception {
    public InsuranceRequiredException(String message) {
        super(message);
    }
}

// Interface for applying insurance
interface applyInsurance {
    boolean applyInsurance(int numberOfGuests, Scanner scanner) throws InsuranceRequiredException;
}

// User class for handling user information and roles
class User implements Serializable {
    private String name;
    private String username;
    private String password;
    private String role; // "admin" or "sales"

    public User(String name, String username, String password, String role) {
    	this.name = name;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getName() { return name; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }

    public boolean checkPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    @Override
    public String toString() {
        return "Username: " + username + " | Role: " + role;
    }
}

// Main class for managing ticket reservations
public class stageD {
    static int ticketCounter = 1; 										// Counter for tickets for unique ticket identification
    
    private static ArrayList<Tickets> storeTickets = new ArrayList<>(); // store Ticket permanently to file
    private static List<Customers> storeCustomers = new ArrayList<>();	// List of customers and their bookings
    private static List<dayTours> tours = new ArrayList<>();			// List of available tours
    private static HashMap<String, User> users = new HashMap<>();		// store User permanently to file
    static Map<Integer, Integer> tourCapacity = new HashMap<>();		// store tour capacity permanently to file

    private static User currentUser; 									// Track the current logged-in user

    private static void printTickets(Collection<Tickets> tickets) {
        System.out.println("Tickets Details:");
        double total = 0;

        for (Tickets ticket : tickets) {
            System.out.println(ticket.toString());
            total += ticket.getTotal(); // Sum up the total sales
        }

        System.out.println("------------------------------- Total: $" + total +"\n");
    }
    
    // Overloaded method for printing tickets from a Customers object
    private static void printTickets(Customers customer) {
        printTickets(customer.getTickets()); // Use the existing method to print the customer's tickets
    }
    
    // Option A
    private static void reserveTickets(Scanner scanner) {
        boolean continueReserve = true; 						// booking session start :)
        List<Tickets> reservingTickets = new ArrayList<>(); 	// list of tickets for a customer

        while (continueReserve) {
            System.out.println("Which type of tour you wish to book \n\tA: City Tour \n\tB: Attractions \n\tC: Queensland \n\tD: Overseas");
            String choice = scanner.nextLine();
            
            List<dayTours> filteredTours = new ArrayList<>(); 	// Loop saved tour and filter tours based on the selected type
            for (dayTours tour : tours) {						
                if (tour.getType().equalsIgnoreCase(choice)) {
                    filteredTours.add(tour);
                }
            }
            
            if (filteredTours.isEmpty()) { 						// Back to the loop if the type is invalid
                System.out.println("Please choose a valid tour type.");
                continue;  
            }

            System.out.println("Pick your choice");
            for (dayTours tour : filteredTours) {
                System.out.println(tour);
            }

            System.out.println("Which tour you wish to buy ticket/s for: ");
            int tourId = scanner.nextInt();
            scanner.nextLine();

            dayTours selectedTour = null;
            for (dayTours tour : filteredTours) {
                if (tour.getID() == tourId) {
                    selectedTour = tour;
                    break;
                }
            }

            if (selectedTour == null) {
                System.out.println("Invalid tour ID. Please try again.");
                continue; 
            }

            // Proceed with booking tickets
            System.out.println("Booking tickets for " + selectedTour.getName());
            System.out.println("How many adult tickets - Maximum 40");
            int adultTickets = scanner.nextInt();
            System.out.println("How many child tickets - Maximum 40");
            int childTickets = scanner.nextInt();
            scanner.nextLine();

            if (selectedTour.checkAvailability(adultTickets, childTickets)) {
                Tickets tickets;
                if (choice.equalsIgnoreCase("C") || choice.equalsIgnoreCase("D")) {
                    tickets = new FlightTickets(tourId, adultTickets, childTickets, selectedTour, currentUser.getName(), "", "");

                    System.out.println("For interstate/overseas travel, please enter at least 1 customer details");
                    System.out.println("Name:");
                    String customerName = scanner.nextLine();
                    System.out.println("Contact number:");
                    String contactNumber = scanner.nextLine();
                    ((FlightTickets) tickets).addCustomerDetails(customerName, contactNumber);

                    int i = 1;
                    while (i < adultTickets + childTickets && askYesNoQuestion(scanner, "Do you want to add more customer details?")) {
                        System.out.println("Name:");
                        customerName = scanner.nextLine();
                        System.out.println("Contact number:");
                        contactNumber = scanner.nextLine();
                        ((FlightTickets) tickets).addCustomerDetails(customerName, contactNumber);
                        i++;
                    }

                    if (selectedTour.requiresInsurance()) { // For international tours (mandatory insurance)
                        ((FlightTickets) tickets).applyInsurance(adultTickets + childTickets, scanner);
                        double insurancePrice = ((FlightTickets) tickets).getPrice();
                        boolean confirmation = askYesNoQuestion(scanner, "Confirm insurance cover for $" + insurancePrice);
                        if (!confirmation) {
                            System.out.println("Sorry, the reservation cannot be completed without purchasing the mandatory insurance.");
                            continue;  // Restart the loop if the insurance is not confirmed
                        }
                    } else if (selectedTour.getType().equals("C")) { // Optional insurance for Queensland tours 
                        boolean purchaseInsurance = askYesNoQuestion(scanner, "Would you like to purchase insurance for this tour?");
                        if (purchaseInsurance) {
                            ((FlightTickets) tickets).applyInsurance(adultTickets + childTickets, scanner);
                        }
                    }

                    System.out.println("Enter boarding airport: ");
                    String boarding = scanner.nextLine();
                    ((FlightTickets) tickets).setBoarding(boarding);

                } else {
                    tickets = new Tickets(tourId, adultTickets, childTickets, selectedTour, currentUser.getName());
                }

                selectedTour.addTickets(tickets, adultTickets, childTickets);
                
                if (selectedTour.getType().equalsIgnoreCase("B")) {
                    System.out.println("1. Travel Australia Office Melbourne CBD\n2. Flinders Station\n3. Southern Cross Station\n4. Queen Victoria Market\n5. Melbourne Museum\r\n"
                            + "\nWhere do you wish to board the bus\nPlease enter your choice: ");
                    String location = scanner.nextLine();
                    tickets.setLocation(location);
                } else if (selectedTour.getType().equalsIgnoreCase("C") || selectedTour.getType().equalsIgnoreCase("D")) {
                    boolean addService = askYesNoQuestion(scanner, "Add Airport Pickup & Drop at the destination at $150 (max 6 pax)?");
                    if (addService) {
                        tickets.addService(scanner);
                    }
                }
                storeTickets.add(tickets);
                reservingTickets.add(tickets);

                System.out.println("Ticket reserved! Your ticket details: ");
                System.out.println(tickets);

                continueReserve = askYesNoQuestion(scanner, "Reserve another tour/attraction ticket to this customer?");
                if (!continueReserve) {
                    Customers customer = new Customers(reservingTickets);
                    storeCustomers.add(customer);
                    System.out.println(customer); 	// print customer ID 
                    printTickets(customer); 		// print customer ticket
                    System.out.println("Reservation completed");
                    return;
                }
            } else {
                System.out.println("Sorry. Not enough slots, booking cannot be made.");
                continueReserve = askYesNoQuestion(scanner, "Would you like to continue booking?");
                if (!continueReserve) {
                    printTickets(reservingTickets);
                    System.out.println("Reservation completed");
                    return;
                }
            }
        }
    }

    public static boolean askYesNoQuestion(Scanner scanner, String message) {
        while (true) {
            System.out.println(message + " (Y/N)");
            char userResponse = scanner.nextLine().trim().toUpperCase().charAt(0);

            if (userResponse == 'Y') return true;
            if (userResponse == 'N') return false;

            System.out.println("Invalid choice, please re-enter.");
        }
    }

    // Option B
    private static void searchTicket(Scanner input) {
        System.out.print("Enter ticket number to search: ");
        int searchId = input.nextInt();
        input.nextLine();

        for (Tickets ticket : storeTickets) {
            if (ticket.getTicketId() == searchId) {
                System.out.println(ticket);
                return;
            }
        }
        System.out.println("Ticket number not found.");
    }

    // Option C
    private static void refund(Scanner input) {
        System.out.print("Enter ticket number to refund: ");
        int searchId = input.nextInt();
        input.nextLine();

        for (Tickets ticket : storeTickets) {
            if (ticket.getTicketId() == searchId) {
                if (askYesNoQuestion(input, "Do you wish to cancel this ticket? By cancelling you receive $" + ticket.getTotal() * 0.75 + " as refund.")) {
                	ticket.setStatus();
                    
                    dayTours refundTour = ticket.tour; // storeCapacity
                    tourCapacity.put(refundTour.getID(), refundTour.getCapacity()); 
                    System.out.println("Cancellation proceeded.");
                } else {
                    System.out.println("Aborted cancellation. Back to the main menu.");
                }
                return;
            }
        }
        System.out.println("Ticket number not found.");
    }
    
    // Option D
    private static void listAvailable() {
        System.out.printf("%s %60s%n", "Tour", "Current Availability");
        for (dayTours tour : tours) {
            System.out.printf("%-53s %d%n", tour.getName(), tour.getCapacity());
        }
        System.out.printf("\n");
    }
    
    // Option E
    private static void printSales() {
        printTickets(storeTickets);
    }
    
    // Option F
    private static void printATourSales(Scanner scanner) {
        System.out.println("Enter tour number to see sales");
        int searchTour = scanner.nextInt();
        scanner.nextLine();

        List<Tickets> filteredTickets = new ArrayList<>();
        for (Tickets ticket : storeTickets) {
            if (ticket.getTourId() == searchTour) {
                filteredTickets.add(ticket);
            }
        }

        if (filteredTickets.isEmpty()) {
            System.out.println("No sale records with this tour number.");
        } else {
            printTickets(filteredTickets);
        }
    }

    // Option G 
    private static void listSalesByUser() {
        TreeMap<String, List<Tickets>> salesByUser = new TreeMap<>(); // TreeMap to alphabetically sort by salesperson's username 
        
        for (Tickets ticket : storeTickets) {
            String salesperson = ticket.getSalespersonName();
            salesByUser.computeIfAbsent(salesperson, k -> new ArrayList<>()).add(ticket); // Add tickets to the list for each salesperson
        }

        for (Map.Entry<String, List<Tickets>> i : salesByUser.entrySet()) { // loop sorted map
            System.out.println("\nSales Executive: " + i.getKey());
            printTickets(i.getValue());
        }
    }


    private static void menu() {
        System.out.println("Travel Australia - Ticket Reservation\n\tA: Reserve Ticket\n\tB: Search Ticket\n\tC: Refund Ticket"
                + "\n\tD: List Availability\n\tE: List-Sales\n\tF: List Sales for a Tour\n\tG: List Sales by Sales Executive\n\tX: Exit"
                + "\nPlease enter your choice: ");
    }

    public static <T> void saveFile(T data, String fileName) throws IOException { 
        try (ObjectOutputStream objectOut = new ObjectOutputStream(new FileOutputStream(fileName))) {
            objectOut.writeObject(data);
        }
    }

    public static <T> T loadFile(String fileName) throws IOException, ClassNotFoundException {
        try (ObjectInputStream objectIn = new ObjectInputStream(new FileInputStream(fileName))) {
            return (T) objectIn.readObject();
        } 
    }

    private static void loadInitialData(){
        try {
            users = loadFile("users.dat");
            storeTickets = loadFile("sales.dat");
            tourCapacity = loadFile("tourCapacity.dat");
            ticketCounter = loadFile("ticketCounter.dat");
            
            int updateCustomerId = loadFile("customerCounter.dat");
            Customers.setCustomerCounter(updateCustomerId);
            
        } 	catch (IOException | ClassNotFoundException e)  {
            System.out.println("No data records found. \nLogin as admin to start the system \n\n[Username: admin | Password: admin] \n");
            users.put("admin", new User("admin", "admin", "admin", "admin")); // If no data is found, initialize with admin login
            ticketCounter = 1;
        } 
    }

    private static void login(Scanner scanner) {
        while (true) {
            System.out.print("Enter details to log in Sales Menu \nUsername: ");
            String username = scanner.nextLine();
            System.out.print("Password: ");
            String password = scanner.nextLine();

            currentUser = users.get(username);

            if (currentUser == null || !currentUser.checkPassword(password)) {
                System.out.println("Invalid username or password. Please try again.");
            } else {
                System.out.println("Login successful. Hello, " + currentUser.getName() + "!");
                break;
            }
        }
    }
    

    private static void saveData() {
        try {
            saveFile(users, "users.dat");
            saveFile(storeTickets, "sales.dat");
            saveFile(tourCapacity, "tourCapacity.dat");
            saveFile(ticketCounter, "ticketCounter.dat");
            saveFile(Customers.getCustomerCounter(), "customerCounter.dat");
        } catch (IOException e) {
            System.out.println("Error saving sales data.");
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        loadInitialData(); 
        
        // Creating the tours and storing them in the list
        tours.add(new CityTour("Melbourne City", 35, 25, 4));
        tours.add(new CityTour("Melbourne City + Yarra River Boat Cruise", 65, 40, 6));
        tours.add(new CityTour("Yarra River Cruise + Melbourne Zoo", 75, 45, 6));
        tours.add(new CityTour("Melbourne City + Melbourne Zoo", 65, 40, 7));
        tours.add(new CityTour("Melbourne City + Melbourne Aquarium", 75, 45, 6));
        tours.add(new Attractions("Great Ocean Road", 135, 90, "Lunch & Supper"));
        tours.add(new Attractions("Yarra Valley Wine Tasting", 85, 60, "Lunch"));
        tours.add(new Attractions("Wilson Prom", 110, 90, "Lunch & Evening Tea"));
        tours.add(new Attractions("Phillip Island + Penguin Parade", 160, 120, "Lunch & Supper"));
        tours.add(new Queensland("Cairns", 850, 700, "Airfare + Accommodation", 5));
        tours.add(new Queensland("Gold Coast", 600, 450, "Airfare + Accommodation", 5));
        tours.add(new International("Phuket", 1350, 1100, "Airfare + Accommodation + Breakfast", 7));
        tours.add(new International("Pattaya", 1400, 1150, "Airfare + Accommodation + Breakfast", 7));
        tours.add(new International("Singapore", 1200, 1000, "Airfare + Accommodation", 4));

        for (dayTours tour : tours) { 									// Update tour capacities from the loaded file
            if (tourCapacity.containsKey(tour.getID())) {
                tour.setCapacity(tourCapacity.get(tour.getID()));  		// Set the stored value to the matched key
            }
        }
        
        login(scanner);

        if (currentUser.getRole().equals("admin")) {
            while (true) {
                if (users.size() >= 4) {
                    System.out.println("Cannot add more than 3 sales executives.");
                    System.out.println("Log in to make sales."); 
                    login(scanner); // Redirect to log in again for making sales
                    break;
                }
                
                System.out.print("\nEnter new Sales Executive's name: ");
                String name = scanner.nextLine();
                System.out.print("Enter username for the new Sales Executive: ");
                String username = scanner.nextLine();
                if (users.containsKey(username)) {
                    System.out.println("Username already exists. Try a different username.");
                    continue;
                }

                System.out.print("Enter password: ");
                String password = scanner.nextLine();
                users.put(username, new User(name, username, password, "sales"));
                saveData();
                System.out.println("Sales Executive added successfully.");

                if (!askYesNoQuestion(scanner, "Do you wish to add one more login")) {
                    login(scanner);
                    break;
                }
            }
        }
        
        while (true) {
            menu();
            String choice = scanner.nextLine();
            char userChoice = choice.toUpperCase().charAt(0);

            switch (userChoice) {
                case 'A': reserveTickets(scanner); break;
                case 'B': searchTicket(scanner); break;
                case 'C': refund(scanner); break;
                case 'D': listAvailable(); break;
                case 'E': printSales(); break;
                case 'F': printATourSales(scanner); break;
                case 'G': listSalesByUser(); break;
                case 'X': saveData(); scanner.close(); return;
                default: System.out.println("Invalid choice. Please try again.");
            }
            saveData();
        }
    }
}

