package com.labreserve.backend.common.enums;

public enum UserRole {
    
    ADMIN("ADMIN", "管理员"),
    USER("USER", "普通用户"),
    MAINTAINER("MAINTAINER", "维修员");
    
    private final String code;
    private final String desc;
    
    UserRole(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDesc() {
        return desc;
    }
    
    public static UserRole fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (UserRole role : UserRole.values()) {
            if (role.getCode().equals(code)) {
                return role;
            }
        }
        return null;
    }
}
