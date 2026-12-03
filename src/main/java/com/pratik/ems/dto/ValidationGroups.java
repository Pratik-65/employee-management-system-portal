package com.pratik.ems.dto;

import jakarta.validation.groups.Default;

public interface ValidationGroups {

    /** Rules that apply only when a new employee is created (the Aadhaar number is not editable later). */
    interface Create extends Default {
    }
}
