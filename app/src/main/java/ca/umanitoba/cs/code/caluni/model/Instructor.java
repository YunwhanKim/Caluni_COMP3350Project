package ca.umanitoba.cs.code.caluni.model;


public class Instructor {
    private Long id; // null when id has not been created
    private String firstName;
    private String lastName; // null when only one name is known

    public Instructor(String firstName, String lastName) {
        this.id = null; // user create - no id
        this.firstName = firstName;
        this.lastName = lastName;
    }

    // getters
    public Long getId() {
        return id;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    // setters
    // for db to assign id's (no validation)
    public void setId(Long id) {
        this.id = id;
    }
}
