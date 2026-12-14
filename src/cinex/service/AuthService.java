package cinex.service;

import cinex.data.DataStore;
import cinex.model.User;
import cinex.ui.BrandColors;
import cinex.ui.EmojiConstants;
import cinex.ui.UIHelper;

public class AuthService {

    public static User showAuthMenu() {
        while (true) {
            UIHelper.clearScreen();
            System.out.println();
            System.out.println();
            UIHelper.printDivider("AUTHENTICATION", BrandColors.CINEX_GOLD);
            System.out.println();
            String[] opts = { "Login", "Sign Up", "Forgot Password", "Exit" };
            UIHelper.printMenuOptions(opts);

            int ch = UIHelper.getIntInput("Select option", 1, 4);
            switch (ch) {
            case 1:
                User u = login();
                if (u != null)
                    return u;
                break;
            case 2:
                User nu = signup();
                if (nu != null)
                    return nu;
                break;
            case 3:
                forgotPassword();
                break;
            case 4:
                return null;
            }
        }
    }

    private static User login() {
        UIHelper.clearScreen();
        UIHelper.printHeader("LOGIN", EmojiConstants.LOCK, BrandColors.CINEX_GOLD);

        String email = UIHelper.getInput(EmojiConstants.EMAIL + " Email").strip();
        String pass = UIHelper.getPassword(EmojiConstants.LOCK + " Password");

        UIHelper.sleep(500);
        User user = DataStore.getInstance().getUserByEmail(email);

        if (user != null && user.matchesPassword(pass)) {
            user.setLoggedIn(true);
            DataStore.getInstance().addActiveSession(user.getUserId());
            UIHelper.showSuccess("Welcome back, " + user.getFullName() + "!");
            return user;
        }
        UIHelper.showError("Invalid email or password!");
        UIHelper.pressEnterToContinue();
        return null;
    }

    private static User signup() {
        UIHelper.clearScreen();
        UIHelper.printHeader("CREATE ACCOUNT", EmojiConstants.PROFILE, BrandColors.CINEX_GOLD);

        String name = UIHelper.getInput(EmojiConstants.PROFILE + " Full Name").strip();
        if (name.isEmpty()) {
            UIHelper.showError("Full name cannot be empty.");
            UIHelper.pressEnterToContinue();
            return null;
        }
        String email = UIHelper.getInput(EmojiConstants.EMAIL + " Email").strip();

        String emailErr = ValidationService.getEmailError(email);
        if (emailErr != null) {
            UIHelper.showError(emailErr);
            UIHelper.pressEnterToContinue();
            return null;
        }

        if (DataStore.getInstance().getUserByEmail(email) != null) {
            UIHelper.showError("Email already registered!");
            UIHelper.pressEnterToContinue();
            return null;
        }

        String phone = UIHelper.getInput(EmojiConstants.PHONE + " Phone").strip();
        String phoneErr = ValidationService.getPhoneError(phone);
        if (phoneErr != null) {
            UIHelper.showError(phoneErr);
            UIHelper.pressEnterToContinue();
            return null;
        }

        if (DataStore.getInstance().getUserByPhone(phone) != null) {
            UIHelper.showError("Phone already registered!");
            UIHelper.pressEnterToContinue();
            return null;
        }
        String pass = readNewPassword("Password");

        int otp = ValidationService.generateOTP();
        String[] otpBox = {
                EmojiConstants.PHONE + " Demo OTP for " + phone, EmojiConstants.LOCK + " Your OTP: "
                        + BrandColors.YELLOW + BrandColors.BOLD + otp + BrandColors.RESET,
                "DO NOT share with anyone" };
        UIHelper.printBox("OTP VERIFICATION", otpBox, BrandColors.CINEX_GOLD);

        int entered = UIHelper.getIntInput("Enter OTP", 1000, 9999);

        if (entered == otp) {
            User user = new User(name, email, phone, pass);
            if (!DataStore.getInstance().addUser(user)) {
                UIHelper.showError("Email or phone already registered!");
                UIHelper.pressEnterToContinue();
                return null;
            }
            user.setLoggedIn(true);
            DataStore.getInstance().addActiveSession(user.getUserId());
            UIHelper.showSuccess("Account Created! Welcome " + name + "!");
            UIHelper.sleep(1000);
            return user;
        }
        UIHelper.showError("Invalid OTP!");
        UIHelper.pressEnterToContinue();
        return null;
    }

    private static void forgotPassword() {
        UIHelper.clearScreen();
        UIHelper.printHeader("RESET PASSWORD", EmojiConstants.LOCK, BrandColors.CINEX_GOLD);

        String phone = UIHelper.getInput(EmojiConstants.PHONE + " Registered Phone").strip();
        User user = DataStore.getInstance().getUserByPhone(phone);

        if (user == null) {
            UIHelper.showError("No account found!");
            UIHelper.pressEnterToContinue();
            return;
        }

        int otp = ValidationService.generateOTP();
        System.out.println("\n  Your OTP: " + otp);
        int entered = UIHelper.getIntInput("Enter OTP", 1000, 9999);

        if (entered == otp) {
            String newPass = readNewPassword("New Password");
            user.setPassword(newPass);
            UIHelper.showSuccess("Password Reset!");
        } else {
            UIHelper.showError("Invalid OTP!");
        }
        UIHelper.pressEnterToContinue();
    }

    private static String readNewPassword(String prompt) {
        while (true) {
            String password = UIHelper.getPassword(prompt);
            if (!password.isBlank())
                return password;
            UIHelper.showError("Password cannot be blank.");
        }
    }
}
