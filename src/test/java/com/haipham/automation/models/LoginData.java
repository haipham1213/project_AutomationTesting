package com.haipham.automation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** One row of negative login test data. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LoginData(String description, String email, String password, String expectedError) {

    @Override
    public String toString() {
        return description;
    }
}
