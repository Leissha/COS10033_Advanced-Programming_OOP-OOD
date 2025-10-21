/* 	Student name: Kha Anh Nguyen
 	Student ID: 103814796
	File name: Task2.java
	Purpose of the program: To produce a Insurance Management System.
	
	Variables explanation: 
		i - index number/ 1st index of 2D array
    
*/
import java.util.Scanner;

enum Type {
    Vehicle, Health, Travel, Property, Pet
}

enum Plan {
    Fortnightly, Monthly, Yearly
}

class Customer {
    private static int idCounter = 1;
    private int customerId;
    private String name;
    private String address;
    private Policy[] policies = new Policy[5];
    private int policyIndex = 0;
    private int policyIdCounter = 1;
    
    public Customer(String name, String address) {
        this.customerId = idCounter++;
        this.name = name;
        this.address = address;
    }

    public int getCustomerId() {
        return this.customerId;
    }

    public String getName() {
        return this.name;
    }

    public String getAddress() {
        return this.address;
    }

    public void addPolicy(Policy policy) {
        if (policyIndex < policies.length) {
        	policy.setPolicyId(policyIdCounter++);
            policies[policyIndex++] = policy;
        } else {
            System.out.println("Policy number for the account reaches maximum.");
        }
    }

    
    public Policy[] getPolicies() {
        return policies;
    }

    public String toString() {
        return "ID: C" + getCustomerId() + ", Customer Name: " + getName() + ", Customer Address: " + getAddress();
    }
}

class Policy {
    private int policyId=1;
    private int customerId;
    private Type type;
    private int value;
    private int duration;
    private int installment;
    private Plan plan;
    private String date;
    private boolean status;

    public Policy(int customerId, Type type, int value, int duration, int installment, Plan plan, String date) {
    	this.customerId = customerId;
        this.type = type;
        this.value = value;
        this.duration = duration;
        this.installment = installment;
        this.plan = plan;
        this.date = date;
        this.status = true;
    }

    public void setPolicyId(int newPolicyId) {
		this.policyId = newPolicyId;	
	}

	public int getCustomerId() {
        return this.customerId;
    }
    public int getPolicyId() {
        return this.policyId;
    }
    public Type getType() {
        return this.type;
    }
    public int getValue() {
        return this.value;
    }
    public int getDuration() {
        return this.duration;
    }
    public int getInstallment() {
        return this.installment;
    }
    public Plan getPlan() {
        return this.plan;
    }
    public String getDate() {
        return this.date;
    }
    public boolean getStatus() {
        return this.status;
    }


    public int setValue(int newValue) {
        return this.value = newValue;
    }
    public int setDuration(int newDuration) {
        return this.duration = newDuration;
    }
    public int setInstallment(int newInstallment) {
        return this.installment = newInstallment;
    }
    public Plan setPlan(Plan newPlan) {
        return this.plan = newPlan;
    }
    public boolean setStatus(boolean newStatus) {
        return this.status = newStatus;
    }
    
    
    public String toString() {
    	String statusState = status ? "active" : "deleted";
        return "Policy ID: P" + getPolicyId() + ", Type: " + getType() + ", Value: " + getValue() + ", Duration: " + getDuration()
                + ", Installment: " + getInstallment() + ", Plan: " + getPlan() + ", Date: " + getDate() + ", Status: " + statusState;
    }
}

public class Task2 {
    private static Scanner input = new Scanner(System.in);
    private static final int SIZE = 7;
    private static Customer[] customers = new Customer[SIZE];
    private static int index = 0;

    private static void menu() {
        System.out.println("1-Add new Customer \n2-Add Policy \n3-Print All Customers \n4-Search Customer \n5-Make Changes \n6-Total Cover Value \n7-Exit");
    }

    // Option 1: Add customer
    private static void addCustomer() {
        if (index >= SIZE) {
            System.out.println("Customers array full.");
            return;
        }
        System.out.print("Enter Customer Name: ");
        String name = input.nextLine();
        System.out.print("Enter Customer Address: ");
        String address = input.nextLine();

        customers[index] = new Customer(name, address);
        index++;
        System.out.println("Customer added.");
    }

    private static int positive(String name) {
        int value;
        do {
            System.out.print(name + ": ");
            value = input.nextInt();
            if (value <= 0)
                System.out.println(name + " cannot be less than or equal to zero. Please re-enter the " + name + ": ");
        } while (value <= 0);
        return value;
    }

    // Option 1: Add Policy
    private static void addPolicy() {
        System.out.print("Enter Customer ID: C");
        int id = input.nextInt();
        input.nextLine(); 

        for (Customer i : customers) {
            if (i != null && i.getCustomerId() == id) {
                int choice;
                
                do {
                    System.out.println("==========Enter New Policy Details==========");
                    System.out.println("Type: 1 - Vehicle ... 2 - Health ... 3 - Property ... 4 - Travel ... 5 - Pet (Enter the number)");
                    int typeIn= input.nextInt();
                    input.nextLine(); 
                    while (typeIn<1 || typeIn>5) {
                    	System.out.print("Please enter a valid Policy Type number");
                    	typeIn= input.nextInt();
                    	input.nextLine(); 
                    }

                    Type type = Type.values()[typeIn - 1];

                    int value = positive("Cover value");
                    int duration = positive("Cover Duration");
                    int installment = positive("Installment Amount");

                    System.out.println("Payment Plan: 1 - Fortnight ... 2 - Monthly ... 3 - Yearly (Enter the number)");
                    int paymentPlan = input.nextInt();
                    input.nextLine(); 
                    while (paymentPlan<1 || paymentPlan>3) {
                    	System.out.print("Please enter a valid Payment Plan number");
                    	paymentPlan= input.nextInt();
                    	input.nextLine(); 
                    }
                    Plan plan = Plan.values()[paymentPlan - 1];

                    System.out.print("Policy Start Date (dd/MM/yyyy): ");
                    String date = input.nextLine();

                    Policy policy = new Policy(id, type, value, duration, installment, plan, date);
                    i.addPolicy(policy);
                    
                    System.out.println("Policy added.");

                    if (policy.getPolicyId() >=5) {
                        System.out.println("Policy number for the account reaches maximum.");
                        choice = 0;
                    } else {
                        System.out.println("Enter 1 - To add one more policy to the customer Or Press any other number to go back to the main menu");
                        choice = input.nextInt();
                        input.nextLine();
                    }
                } while (choice == 1);
                return;
            }
        }
        System.out.println("Customer not found.");
    }

    // Option 3 - Print customer details
    private static void printDetails(int opt) {
    	int sum =0;
        System.out.println("Customer Details:");
        for (Customer i : customers) {
            if (i != null) {
            	if(opt==3) {
            		System.out.println(i);
            	}
                for (Policy policy : i.getPolicies()) {
                    if (policy != null) {
                    	if(opt==3) {
                    		System.out.println("    " + policy);
                    	}
                        sum+=policy.getValue();
                    }
                }
            }
        }
        if(opt==6) {
        	System.out.println("Total cover value is: $" + sum);
        }
    }

    
    // Option 4 - Search customer by ID
    private static void searchCustomer(int opt) {
        System.out.print("Enter customer ID to search: C");
        int searchCId = input.nextInt();
        input.nextLine();

        int noPolicyAlert = 0;
        for (Customer customer : customers) {
            if (customer != null && customer.getCustomerId() == searchCId) {
                System.out.println(customer);
                for (Policy i : customer.getPolicies()) {
                    if (i != null) {
                        if(opt == 5) {
                        	makeChange(customer);
                        	return;
                        }
                        System.out.println("    " + i);
                        noPolicyAlert++;
                    }
                    if (noPolicyAlert==0) {
                    	System.out.println("Sorry there is no policy with this ID. \nPlease create a new policy to make any changes.\n");
                    	noPolicyAlert++;
                    }
                }
                return;
            }
        }
        System.out.println("Customer not found.");
    }
    
    // Option 5 - Make change
    private static void makeChange(Customer customer) {
        System.out.println("Enter the Policy ID to make changes: P");
        int searchPId = input.nextInt();
        
        for (Policy i : customer.getPolicies()) {
            if (i != null && i.getPolicyId() == searchPId) {
                System.out.println("Select 1 - Change cover value\r\n    2 - Change duration\r\n    3 - Change installment amount\r\n    4 - Payment Plan\r\n    5 - Delete Policy");
                int choice = input.nextInt();
                input.nextLine(); 

                switch (choice) {
                    case 1:
                        int value = positive("New cover value");
                        i.setValue(value);
                        System.out.println("Cover value updated");
                        break;
                    case 2:
                    	int duration = positive("New cover duration"); 
                        i.setDuration(duration);
                        System.out.println("Cover duration updated");
                        break;
                    case 3:
                    	int installment = positive("New installment amount");
                        i.setInstallment(installment);
                        System.out.println("Installment amount updated");
                        break;
                    case 4:
                    	System.out.println("New Payment Plan: 1 - Fortnight ... 2 - Monthly ... 3 - Yearly (Enter the number)");
                        int paymentPlan = input.nextInt();
                        input.nextLine(); 
                        while (paymentPlan<1 || paymentPlan>3) {
                            System.out.print("Please enter a valid Payment Plan number");
                            paymentPlan= input.nextInt();
                            input.nextLine(); 
                        }
                        Plan newPlan = Plan.values()[paymentPlan - 1];
                        i.setPlan(newPlan);
                        System.out.println("Payment plan updated");
                        break;
                    case 5:
                    	i.setStatus(false);
                    	System.out.println("Policy deleted");
                    	System.out.println(i);
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
                return;
            }
        }
    }
    
    public static void main(String[] args) {
        
        while (true) {
            menu();
            int choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1:
                    addCustomer();
                    break;
                case 2:
                    addPolicy();
                    break;
                case 3:
                    printDetails(3);
                    break;
                case 4:
                    searchCustomer(4);
                    break;
                case 5:
                	searchCustomer(5);
                    break;
                case 6:
                	printDetails(6);
                    break;
                case 7:
                    System.out.println("Program closed.");
                    input.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}
