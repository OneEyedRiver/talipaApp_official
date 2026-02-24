package com.example.talipaapp;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("f_name")
    private String f_name;

    @SerializedName("l_name")
    private String l_name;

    @SerializedName("username")
    private String username;

    @SerializedName("email")
    private String email;

    @SerializedName("phone_number")
    private String phone_number;

    @SerializedName("password")
    private String password;

    @SerializedName("password_confirmation")
    private String password_confirmation;

    @SerializedName("accepted_terms")
    private boolean accepted_terms;

    @SerializedName("accepted_privacy")
    private boolean accepted_privacy;

    // Constructors
     User(String f_name, String l_name, String username, String email,
                String phone_number, String password, String password_confirmation, boolean accepted_terms, boolean accepted_privacy) {
        this.f_name = f_name;
        this.l_name = l_name;
        this.username = username;
        this.email = email;
        this.phone_number = phone_number;
        this.password = password;
        this.password_confirmation = password_confirmation;
         this.accepted_terms = accepted_terms;
         this.accepted_privacy = accepted_privacy;
         this.accepted_terms = accepted_terms;
         this.accepted_privacy = accepted_privacy;
    }

     User(String email, String password) {
        this.email = email;
        this.password = password;
    }



    public String getFname(){
        return f_name;
    }
    public String getLname(){
        return l_name;
    }
    public String getUname(){
        return username;
    }
    public String getEmail(){
        return email;
    }
    public String getPhone(){
        return phone_number;
    }
    public String getPassword(){
        return password;
    }
    public String getPassword_confirmation(){
        return password_confirmation;
    }

    public boolean isAcceptedTerms() { return accepted_terms; }
    public boolean isAcceptedPrivacy() { return accepted_privacy; }



}
