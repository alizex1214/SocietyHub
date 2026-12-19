package com.example.societyhub.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

public class HashUtilTest {
    @Test public void sameInput_sameHash() {
        assertEquals(HashUtil.hashPassword("a@b.com", "Demo123"), HashUtil.hashPassword("a@b.com", "Demo123"));
    }
    @Test public void emailIsCaseInsensitive() {
        assertEquals(HashUtil.hashPassword("A@B.com", "Demo123"), HashUtil.hashPassword("a@b.com", "Demo123"));
    }
    @Test public void differentPassword_differentHash() {
        assertNotEquals(HashUtil.hashPassword("a@b.com", "Demo123"), HashUtil.hashPassword("a@b.com", "Demo124"));
    }
    @Test public void differentEmail_differentHash() {
        assertNotEquals(HashUtil.hashPassword("a@b.com", "Demo123"), HashUtil.hashPassword("c@d.com", "Demo123"));
    }
    @Test public void hashIsSha256Hex() {
        assertEquals(64, HashUtil.hashPassword("a@b.com", "Demo123").length());
    }
}
