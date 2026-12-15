package ca.umanitoba.cs.code.caluni.model;

import com.password4j.Hash;

import java.util.Arrays;

import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidEmailException;
import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidPasswordException;
import ca.umanitoba.cs.code.caluni.model.exceptions.InvalidUserException;
import ca.umanitoba.cs.code.caluni.utils.HashingUtils;
import ca.umanitoba.cs.code.caluni.utils.StringUtils;

public class User {

    private Long id;
    private final String username;
    private Hash passHash;
    private String firstName;
    private String lastName;
    private String email;

    // new user (needs validation and hashing)
    public User(String username, String password, String firstName, String lastName, String email) throws InvalidUserException {
        validateCredentials(username, password, firstName, lastName, email);
        this.username = username.trim();
        this.passHash = HashingUtils.hashString(password);
        this.firstName = firstName.trim();
        this.lastName = lastName.trim();
        this.email = email.trim();
    }

    // exising user from db (no re-validation/re-hashing)
    public User(Long id, String username, Hash passHash, String firstName, String lastName, String email) {
        this.id = id;
        this.username = username;
        this.passHash = passHash;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    // getters
    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return firstName + " " + lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHashString() {
        return passHash.getResult();
    }

    // setters
    // for db to assign an id (no validation)
    public void setId(Long id) {
        this.id = id;
    }


    public boolean checkPassword(String attempt) {
        return attempt != null && HashingUtils.verifyHash(attempt, passHash);
    }


    /**
     * empty fields are checked first, so the more specific exceptions are only thrown for fields that were filled in
     *
     * @throws InvalidUserException     if any field is null/empty
     * @throws InvalidEmailException    if the email is not properly formatted
     * @throws InvalidPasswordException if the password does not meet the password requirements
     */
    private static void validateCredentials(String username, String password, String firstName, String lastName, String email) throws InvalidUserException {

        // the password is not trimmed since it is hashed exactly as entered
        if (!StringUtils.verifyNotEmpty(Arrays.asList(username, password, firstName, lastName, email))) {
            throw new InvalidUserException();
        }

        if (!StringUtils.validateEmail(email)) {
            throw new InvalidEmailException();
        }

        if (!StringUtils.validatePassword(password)) {
            throw new InvalidPasswordException();
        }
    }
}
