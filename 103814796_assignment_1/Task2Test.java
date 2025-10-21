/*  
    Student name: Kha Anh Nguyen
    Student ID: 103814796
    File name: Task2.java
    Purpose of the program: To produce an Insurance Management System.
  
    Test case functions explain:
    - testAddCustomer: Verifies the creation of customers, invalid inputs: empty names.
    - testAddPolicy: Ensures policies are correctly added to customers, invalid: negative parameter.
    - testMakeChange: Tests the ability to modify existing policy details, invalid: negative cover values.
 */
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class Task2Test {

    @Test
    void testAddCustomer() {
        // Valid Input 1
        Customer customer1 = new Customer("A", "address1");
        assertEquals("C1", "C" + customer1.getCustomerId());
        assertEquals("address1", customer1.getAddress());

        // Valid Input 2
        Customer customer2 = new Customer("B", "address2");
        assertEquals("B", customer2.getName());
        assertEquals("address2", customer2.getAddress());
        
        // Invalid Input (empty name but still pass since no validate in constructor)
        Customer customer3 = new Customer("", "");
        assertEquals("C3", "C" + customer3.getCustomerId());
        assertEquals("", customer3.getName());
        assertEquals("", customer3.getAddress());
    }

    @Test
    void testAddPolicy() {
        Customer customer = new Customer("A", "address1");

        // Valid Input 1
        Policy policy1 = new Policy(customer.getCustomerId(), Type.Vehicle, 1, 1, 1, Plan.Monthly, "1/1/2001");
        assertEquals("P1", "P" + policy1.getPolicyId());

        // Valid Input 2
        Policy policy2 = new Policy(customer.getCustomerId(), Type.Health, 2, 2, 2, Plan.Fortnightly, "2/1/2001");
        assertEquals(Type.Health, policy2.getType());

        // Invalid Input (Input negative values for the parameters, but test case still pass since no validate in constructor)
        Policy policy3 = new Policy(customer.getCustomerId(), Type.Property, -3, 3, -3, Plan.Yearly, "3/1/2001");
        assertEquals(-3, policy3.getValue());  
    }

    @Test
    void testMakeChange() {
        Customer customer = new Customer("A", "address1");

        // Add a policy to test modifications
        Policy policy = new Policy(customer.getCustomerId(), Type.Vehicle,  1, 1, 1, Plan.Monthly, "1/1/2001");
        customer.addPolicy(policy);

        // Valid Input 1: Change cover value
        policy.setValue(2);
        assertEquals(2, policy.getValue());

        // Valid Input 2: Change installment amount
        policy.setInstallment(3);
        assertEquals(3, policy.getInstallment());

        // Invalid Input: Set negative cover value (no validation in the method, but we can still test it)
        policy.setValue(-4);
        assertEquals(-4, policy.getValue());  
    }
}
