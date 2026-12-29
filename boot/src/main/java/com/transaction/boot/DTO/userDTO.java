package com.transaction.boot.DTO;

public class userDTO {
    private String userID;
    private String userPass;
    private String userName;
    private String userRole;
    private String enabled;
    private String regDate;

    public userDTO(){

    }

    public userDTO(String userID, String userPass, String userName, String userRole, String enabled, String regDate){
        this.userID = userID;
        this.userPass = userPass;
        this.userName = userName;
        this.userRole = userRole;
        this.enabled = enabled;
        this.regDate = regDate;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
    }

    public String getUserPass() {
        return userPass;
    }

    public void setUserPass(String userPass) {
        this.userPass = userPass;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserRole() {
        return userRole;
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }

    public String getEnabled() {
        return enabled;
    }

    public void setEnabled(String enabled) {
        this.enabled = enabled;
    }

    public String getRegDate() {
        return regDate;
    }

    public void setRegDate(String regDate) {
        this.regDate = regDate;
    }

}
