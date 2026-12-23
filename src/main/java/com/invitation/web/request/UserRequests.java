package com.invitation.web.request;

import com.invitation.common.constant.UserRole;
import com.invitation.common.constant.UserStatus;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

public final class UserRequests {
    private UserRequests() {}

    @Getter @Setter
    public static class Profile {
        @NotBlank @Size(max=100) private String fullName;
        @Pattern(regexp="^[0-9+-]{8,15}$") private String phone;
    }

    @Getter @Setter
    public static class Create extends Profile {
        @NotBlank @Email @Size(max=255) private String email;
        @NotBlank @Size(min=8,max=72) private String password;
        @NotNull private UserRole role;
    }

    @Getter @Setter
    public static class Edit extends Profile {
        @NotNull @Positive private Long id;
        @NotNull @PositiveOrZero private Integer updateCount;
        @NotBlank @Email @Size(max=255) private String newEmail;
        @Size(min=8,max=72) private String password;

        public void setPassword(String value) {
            password = value == null || value.isBlank() ? null : value;
        }
    }

    @Getter @Setter
    public static class Access {
        @NotNull @PositiveOrZero private Integer updateCount;
        @NotNull private UserRole role;
        @NotNull private UserStatus status;
    }

    @Getter @Setter
    public static class Password {
        @NotBlank @Size(max=72) private String currentPassword;
        @NotBlank @Size(min=8,max=72) private String password;
    }
}
