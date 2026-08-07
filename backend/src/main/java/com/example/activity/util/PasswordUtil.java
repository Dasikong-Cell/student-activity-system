package com.example.activity.util;

import cn.hutool.crypto.digest.BCrypt;

public class PasswordUtil {

    public static String encode(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    public static boolean check(String raw, String encoded) {
        return BCrypt.checkpw(raw, encoded);
    }
}
