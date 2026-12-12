package com.mateja.termin.auth.dto;

import com.mateja.termin.user.Role;

public enum AccountType {
    CLIENT,
    OWNER;
    public Role toRole()
    {
        return switch (this)
        {
            case CLIENT -> Role.CLIENT;
            case OWNER -> Role.OWNER;
        };
    }
}
