package com.electricitybill.model;

/**
 * Model class representing a Consumer
 * Demonstrates OOP - Encapsulation
 */
public class Consumer {

    private int consumerId;
    private String name;
    private String email;
    private String password;
    private String address;
    private String state;
    private String role; // ADMIN or CONSUMER

    // Default constructor
    public Consumer() {}

    // Parameterized constructor
    public Consumer(String name, String email, String password, String address, String state) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.address = address;
        this.state = state;
        this.role = "CONSUMER";
    }

    // Getters and Setters
    public int getConsumerId() { return consumerId; }
    public void setConsumerId(int consumerId) { this.consumerId = consumerId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    @Override
    public String toString() {
        return "Consumer{id=" + consumerId + ", name=" + name + ", state=" + state + "}";
    }
}
