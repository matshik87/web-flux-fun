package com.webflux.service.user;

/**
 * temp.
 */
public class BCrypt {
    public static String gensalt() {
        return "abcde";
    }

    public static String hashpw(String password, String salt) {
        return password + salt;
    }
}
