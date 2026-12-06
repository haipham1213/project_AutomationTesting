package com.haipham.automation.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Test user. Field names match the JSON test data; {@link #toApiForm()} maps them to the API parameter names.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {

    private String title;        // "Mr" or "Mrs"
    private String name;
    private String email;
    private String password;
    private String birthDay;     // "1".."31"
    private String birthMonth;   // "1".."12"
    private String birthYear;
    private String firstName;
    private String lastName;
    private String company;
    private String address1;
    private String address2;
    private String country;
    private String state;
    private String city;
    private String zipcode;
    private String mobileNumber;

    public User() {
    }

    /** Copy constructor, handy for building a modified user (e.g. update account). */
    public User(User other) {
        this.title = other.title;
        this.name = other.name;
        this.email = other.email;
        this.password = other.password;
        this.birthDay = other.birthDay;
        this.birthMonth = other.birthMonth;
        this.birthYear = other.birthYear;
        this.firstName = other.firstName;
        this.lastName = other.lastName;
        this.company = other.company;
        this.address1 = other.address1;
        this.address2 = other.address2;
        this.country = other.country;
        this.state = other.state;
        this.city = other.city;
        this.zipcode = other.zipcode;
        this.mobileNumber = other.mobileNumber;
    }

    /** Form parameters expected by /api/createAccount and /api/updateAccount. */
    public java.util.Map<String, String> toApiForm() {
        java.util.Map<String, String> form = new java.util.LinkedHashMap<>();
        form.put("name", name);
        form.put("email", email);
        form.put("password", password);
        form.put("title", title);
        form.put("birth_date", birthDay);
        form.put("birth_month", birthMonth);
        form.put("birth_year", birthYear);
        form.put("firstname", firstName);
        form.put("lastname", lastName);
        form.put("company", company);
        form.put("address1", address1);
        form.put("address2", address2);
        form.put("country", country);
        form.put("zipcode", zipcode);
        form.put("state", state);
        form.put("city", city);
        form.put("mobile_number", mobileNumber);
        return form;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getBirthDay() { return birthDay; }
    public void setBirthDay(String birthDay) { this.birthDay = birthDay; }
    public String getBirthMonth() { return birthMonth; }
    public void setBirthMonth(String birthMonth) { this.birthMonth = birthMonth; }
    public String getBirthYear() { return birthYear; }
    public void setBirthYear(String birthYear) { this.birthYear = birthYear; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    public String getAddress1() { return address1; }
    public void setAddress1(String address1) { this.address1 = address1; }
    public String getAddress2() { return address2; }
    public void setAddress2(String address2) { this.address2 = address2; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getZipcode() { return zipcode; }
    public void setZipcode(String zipcode) { this.zipcode = zipcode; }
    public String getMobileNumber() { return mobileNumber; }
    public void setMobileNumber(String mobileNumber) { this.mobileNumber = mobileNumber; }

    @Override
    public String toString() {
        return "User{name='" + name + "', email='" + email + "'}";
    }
}
