package com.novaplay.module.user.domain.enums;

/**
 * Gender stored as TINYINT in user_profile.gender (0 unknown / 1 male / 2 female).
 */
public enum Gender {

    UNKNOWN(0),
    MALE(1),
    FEMALE(2);

    private final int code;

    Gender(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static Gender ofCode(Integer code) {
        if (code == null) {
            return UNKNOWN;
        }
        for (Gender gender : values()) {
            if (gender.code == code) {
                return gender;
            }
        }
        return UNKNOWN;
    }
}
