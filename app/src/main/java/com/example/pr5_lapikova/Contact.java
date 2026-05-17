package com.example.pr5_lapikova;

public class Contact {
    private int id;
    private String name;
    private String phone;
    private String email;
    private String address;
    private int age;

    public Contact(String name, String phone, String email, String address, int age) {
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.age = age;
    }

    public Contact(int id, String name, String phone, String email, String address, int age) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.age = age;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    @Override
    public String toString() {
        return "ID: " + id + "\n" +
                "Имя: " + name + "\n" +
                "Телефон: " + phone + "\n" +
                "Email: " + email + "\n" +
                "Адрес: " + address + "\n" +
                "Возраст: " + age;
    }
}
