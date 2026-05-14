package com.auction;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Class representing a Bank.
 */
public class Bank {
    private static final Logger logger = LoggerFactory.getLogger(Bank.class);
    private List<Customer> customerList;

    public Bank() {
        this.customerList = new ArrayList<>();
    }

    public List<Customer> getCustomerList() {
        return customerList;
    }

    /**
     * Set list of customers.
     *
     * @param customerList the list to set.
     */
    public void setCustomerList(List<Customer> customerList) {
        if (customerList == null) {
            this.customerList = new ArrayList<>();
        } else {
            this.customerList = customerList;
        }
    }

    /**
     * Reads customer data from input stream.
     */
    public void readCustomerList(InputStream inputStream) {
        logger.debug("Starting to read customer data...");
        if (inputStream == null) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            Customer current = null;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                processLine(line, current);
            }
        } catch (Exception e) {
            logger.error("Error reading customer list: {}", e.getMessage());
        }
    }

    private void processLine(String line, Customer current) {
        int lastSpace = line.lastIndexOf(' ');
        if (lastSpace <= 0) {
            return;
        }
        String lastToken = line.substring(lastSpace + 1).trim();

        if (lastToken.matches("\\d{9}")) {
            String name = line.substring(0, lastSpace).trim();
            current = new Customer(Long.parseLong(lastToken), name);
            customerList.add(current);
            logger.info("Added customer: {}", name);
        } else if (current != null) {
            String[] parts = line.split("\\s+");
            if (parts.length >= 3) {
                long num = Long.parseLong(parts[0]);
                double bal = Double.parseDouble(parts[2]);
                if (parts[1].equals(Account.CHECKING_TYPE)) {
                    current.addAccount(new CheckingAccount(num, bal));
                } else if (parts[1].equals(Account.SAVINGS_TYPE)) {
                    current.addAccount(new SavingsAccount(num, bal));
                }
            }
        }
    }

    /**
     * Returns info sorted by ID.
     */
    public String getCustomersInfoByIdOrder() {
        customerList.sort(Comparator.comparingLong(Customer::getIdNumber));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < customerList.size(); i++) {
            sb.append(customerList.get(i).getCustomerInfo());
            if (i < customerList.size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    /**
     * Returns info sorted by Name.
     */
    public String getCustomersInfoByNameOrder() {
        List<Customer> copy = new ArrayList<>(customerList);
        copy.sort((c1, c2) -> {
            int res = c1.getFullName().compareTo(c2.getFullName());
            return res != 0 ? res : Long.compare(c1.getIdNumber(), c2.getIdNumber());
        });
        StringBuilder sb = new StringBuilder();
        for (Customer c : copy) {
            sb.append(c.getCustomerInfo()).append("\n");
        }
        return sb.toString().trim();
    }
}