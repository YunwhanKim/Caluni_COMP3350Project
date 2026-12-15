package ca.umanitoba.cs.code.caluni.utils;

// https://github.com/Password4j/password4j

import com.password4j.Hash;
import com.password4j.Password;

public class HashingUtils {

    public static Hash hashString(String password) {
        return Password.hash(password).withArgon2();
    }

    public static boolean verifyHash(String password, Hash hash) {
        return Password.check(password, hash);
    }

}
