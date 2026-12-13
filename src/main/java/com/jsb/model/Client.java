
package com.jsb.model;

public class Client {

    private int clientId;
    private String name;
    private String phone;
    private String email;
    private String password;
    private String gender;

    public Client(String name, String phone,
                  String email, String password,
                  String gender) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.password = password;
        this.gender = gender;
    }

    public int getClientId() {
        return clientId;
    }

    public void setClientId(int clientId) {
        this.clientId = clientId;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getGender() {
        return gender;
    }
}
