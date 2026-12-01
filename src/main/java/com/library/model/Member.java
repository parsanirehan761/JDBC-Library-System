package com.library.model;

import java.time.LocalDate;

public record Member(int id, String fullName, String email, String phone, String address,
                     LocalDate registrationDate, String status) {
}
