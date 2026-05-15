package com.kumbarakala.model;

public class Artisan {
    private String name;
    private String village;
    private String experience;
    private String story;
    private String phone;
    private String avatarUrl;

    public Artisan(String name, String village, String experience,
                   String story, String phone, String avatarUrl) {
        this.name = name;
        this.village = village;
        this.experience = experience;
        this.story = story;
        this.phone = phone;
        this.avatarUrl = avatarUrl;
    }

    public String getName()       { return name; }
    public String getVillage()    { return village; }
    public String getExperience() { return experience; }
    public String getStory()      { return story; }
    public String getPhone()      { return phone; }
    public String getAvatarUrl()  { return avatarUrl; }

    public void setName(String name)   { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
}
