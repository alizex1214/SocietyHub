package com.example.societyhub.util;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ValidatorTest {
    @Test public void validEmail_accepted() { assertTrue(Validator.isEmail("student@society.edu")); }
    @Test public void emailWithoutAt_rejected() { assertFalse(Validator.isEmail("student.society.edu")); }
    @Test public void emailWithoutDomain_rejected() { assertFalse(Validator.isEmail("student@")); }
    @Test public void nullEmail_rejected() { assertFalse(Validator.isEmail(null)); }

    @Test public void strongPassword_accepted() { assertTrue(Validator.isStrongPassword("Demo123")); }
    @Test public void shortPassword_rejected() { assertFalse(Validator.isStrongPassword("a1b2")); }
    @Test public void passwordWithoutDigit_rejected() { assertFalse(Validator.isStrongPassword("abcdefgh")); }
    @Test public void passwordWithoutLetter_rejected() { assertFalse(Validator.isStrongPassword("12345678")); }

    @Test public void studentId_valid() { assertTrue(Validator.isStudentId("CS-1001")); }
    @Test public void studentId_tooShort() { assertFalse(Validator.isStudentId("A1")); }
    @Test public void studentId_badCharacters() { assertFalse(Validator.isStudentId("CS 1001!")); }

    @Test public void blankString_rejected() { assertFalse(Validator.isNotBlank("   ")); }
    @Test public void normalString_accepted() { assertTrue(Validator.isNotBlank("Drama")); }
}
