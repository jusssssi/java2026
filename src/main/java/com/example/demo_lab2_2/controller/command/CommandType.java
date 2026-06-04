package com.example.demo_lab2_2.controller.command;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;

public enum CommandType {
    SHOW_REGISTER("showRegister"),
    REGISTER("register"),
    SHOW_LOGIN("showLogin"),
    LOGIN("login"),
    LOGOUT("logout"),
    VERIFY("verify"),
    RESEND_VERIFICATION("resendVerification"),
    SHOW_PROFILE("showProfile"),
    UPDATE_PROFILE("updateProfile"),
    SHOW_USERS("showUsers"),
    DELETE_USER("deleteUser"),
    UPLOAD_AVATAR("uploadAvatar"),
    DOWNLOAD_AVATAR("downloadAvatar"),
    SHOW_USERS_PAGINATED("showUsersPaginated"),
    DEFAULT(null);

    private static final Logger logger = LogManager.getLogger(CommandType.class);
    private final String action;
    private Command command;

    CommandType(String action) {
        this.action = action;
    }

    public Command getCommand() {
        if (command == null) {
            command = createCommand();
        }
        return command;
    }

    private Command createCommand() {
        switch (this) {
            case SHOW_REGISTER:
                return new ShowRegisterCommand();
            case REGISTER:
                return new RegisterCommand();
            case SHOW_LOGIN:
                return new ShowLoginCommand();
            case LOGIN:
                return new LoginCommand();
            case LOGOUT:
                return new LogoutCommand();
            case VERIFY:
                return new VerifyCommand();
            case RESEND_VERIFICATION:
                return new ResendVerificationCommand();
            case SHOW_PROFILE:
                return new ShowProfileCommand();
            case UPDATE_PROFILE:
                return new UpdateProfileCommand();
            case SHOW_USERS:
                return new ShowUsersCommand();
            case DELETE_USER:
                return new DeleteUserCommand();
            case UPLOAD_AVATAR:
                return new UploadAvatarCommand();
            case DOWNLOAD_AVATAR:
                return new DownloadAvatarCommand();
            case SHOW_USERS_PAGINATED:
                return new ShowUsersPaginatedCommand();
            default:
                return new ShowRegisterCommand();
        }
    }

    public static Command getCommand(String action) {
        logger.debug("Получение команды для action: {}", action);

        if (action == null || action.isBlank()) {
            return DEFAULT.getCommand();
        }

        return Arrays.stream(values())
                .filter(type -> action.equals(type.action))
                .findFirst()
                .orElse(DEFAULT)
                .getCommand();
    }
}