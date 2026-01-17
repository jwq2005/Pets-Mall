package com.example.petsmall.payload;

public class ReviewInfoDTO {
    private String serviceName;
    private Integer userId;
    private String userName;
    private int rating;
    private String comment;

    public ReviewInfoDTO(String serviceName, Integer userId,String userName, int rating, String comment) {
        this.serviceName = serviceName;
        this.userId = userId;
        this.rating = rating;
        this.userName = userName;
        this.comment = comment;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}