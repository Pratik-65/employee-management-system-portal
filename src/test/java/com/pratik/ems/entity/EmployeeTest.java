package com.pratik.ems.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmployeeTest {

    @Test
    void aadhaarIsMaskedExceptLastFourDigits() {
        Employee employee = new Employee();
        employee.setAadhaarNumber("234567891234");

        assertEquals("XXXX XXXX 1234", employee.getMaskedAadhaar());
    }

    @Test
    void maskedAadhaarIsEmptyWhenNumberIsMissing() {
        assertEquals("", new Employee().getMaskedAadhaar());
    }
}
