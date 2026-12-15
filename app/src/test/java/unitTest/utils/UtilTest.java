package unitTest.utils;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.password4j.Hash;

import org.junit.Test;

import java.util.Arrays;

import ca.umanitoba.cs.code.caluni.utils.HashingUtils;
import ca.umanitoba.cs.code.caluni.utils.StringUtils;

public class UtilTest {

    /**
     * test that null, empty and whitespace-only strings count as empty
     */
    @Test
    public void testVerifyNotEmpty() {
        assertTrue(StringUtils.verifyNotEmpty("text"));
        assertTrue(StringUtils.verifyNotEmpty("  text  "));
        assertFalse(StringUtils.verifyNotEmpty(""));
        assertFalse(StringUtils.verifyNotEmpty("   "));
        assertFalse(StringUtils.verifyNotEmpty((String) null));

        assertTrue(StringUtils.verifyNotEmpty(Arrays.asList("a", "b", "c")));
        assertFalse(StringUtils.verifyNotEmpty(Arrays.asList("a", " ", "c")));
        assertFalse(StringUtils.verifyNotEmpty(Arrays.asList("a", null, "c")));
    }

    /**
     * test the minimum password length boundary
     */
    @Test
    public void testValidatePassword() {
        assertTrue(StringUtils.validatePassword("12345678"));
        assertTrue(StringUtils.validatePassword("a much longer password"));
        assertFalse(StringUtils.validatePassword("1234567"));
        assertFalse(StringUtils.validatePassword("        "));
        assertFalse(StringUtils.validatePassword(""));
        assertFalse(StringUtils.validatePassword(null));
    }

    /**
     * test valid and incorrectly formatted emails
     */
    @Test
    public void testValidateEmail() {
        assertTrue(StringUtils.validateEmail("student@myumanitoba.ca"));
        assertTrue(StringUtils.validateEmail("first.last@cs.umanitoba.ca"));
        assertTrue(StringUtils.validateEmail("  student@myumanitoba.ca  "));

        assertFalse(StringUtils.validateEmail("student"));
        assertFalse(StringUtils.validateEmail("student@myumanitoba"));
        assertFalse(StringUtils.validateEmail("@myumanitoba.ca"));
        assertFalse(StringUtils.validateEmail("student@@myumanitoba.ca"));
        assertFalse(StringUtils.validateEmail("stu dent@myumanitoba.ca"));
        assertFalse(StringUtils.validateEmail(""));
        assertFalse(StringUtils.validateEmail(null));
    }

    /**
     * test hashing a password and verifying it exactly as entered
     */
    @Test
    public void testHashAndVerifyPassword() {
        String password = "password123 ";
        Hash hash = HashingUtils.hashString(password);

        assertNotEquals(password, hash.getResult());
        assertTrue(HashingUtils.verifyHash(password, hash));
        assertFalse(HashingUtils.verifyHash("wrongpassword", hash));
        assertFalse(HashingUtils.verifyHash("password123", hash));
    }
}
