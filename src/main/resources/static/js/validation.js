document.addEventListener("DOMContentLoaded", function () {

    function showFieldError(inputId, errorId, message) {
        const inputElement = document.getElementById(inputId);
        const errorElement = document.getElementById(errorId);
        
        if (inputElement) {
            inputElement.classList.add("border-red-500", "focus:ring-red-500");
        }
        if (errorElement) {
            errorElement.textContent = message;
            errorElement.classList.remove("hidden");
        }
    }

    function clearErrors(formId) {
        const form = document.getElementById(formId);
        if (!form) return;
        
        const errorElements = form.querySelectorAll('span[id$="Error"]');
        errorElements.forEach(el => {
            el.textContent = "";
            el.classList.add("hidden");
        });

        const inputs = form.querySelectorAll('input');
        inputs.forEach(input => {
            input.classList.remove("border-red-500", "focus:ring-red-500");
        });
    }

    /* Login Form Validation */
    const loginForm = document.getElementById("loginForm");
    if (loginForm) {
        loginForm.addEventListener("submit", function (e) {
            clearErrors("loginForm");
            const email = document.getElementById("loginEmail").value.trim();
            const password = document.getElementById("loginPassword").value.trim();
            let isValid = true;

            if (email === "") {
                showFieldError("loginEmail", "loginEmailError", "Email is required");
                isValid = false;
            }
            if (password === "") {
                showFieldError("loginPassword", "loginPasswordError", "Password is required");
                isValid = false;
            } else if (password.length < 6) {
                showFieldError("loginPassword", "loginPasswordError", "Password must be minimum 6 characters");
                isValid = false;
            }

            if (!isValid) {
                e.preventDefault();
            }
        });
    }

    /* Signup Form Validation */
    const signupForm = document.getElementById("signupForm");
    if (signupForm) {
        signupForm.addEventListener("submit", function (e) {
            clearErrors("signupForm");
            const name = document.getElementById("signupName").value.trim();
            const email = document.getElementById("signupEmail").value.trim();
            const password = document.getElementById("signupPassword").value.trim();
            const confirmPassword = document.getElementById("signupConfirmPassword").value.trim();
            let isValid = true;

            if (name === "") {
                showFieldError("signupName", "signupNameError", "Name is required");
                isValid = false;
            }
            if (email === "") {
                showFieldError("signupEmail", "signupEmailError", "Email is required");
                isValid = false;
            }
            if (password === "") {
                showFieldError("signupPassword", "signupPasswordError", "Password is required");
                isValid = false;
            } else if (password.length < 6) {
                showFieldError("signupPassword", "signupPasswordError", "Password must be minimum 6 characters");
                isValid = false;
            }
            if (confirmPassword === "") {
                showFieldError("signupConfirmPassword", "signupConfirmPasswordError", "Please confirm your password");
                isValid = false;
            } else if (password !== confirmPassword) {
                showFieldError("signupConfirmPassword", "signupConfirmPasswordError", "Passwords do not match");
                isValid = false;
            }

            if (!isValid) {
                e.preventDefault();
            }
        });
    }

    /* Forgot Password Form Validation */
    const forgotForm = document.getElementById("forgotForm");
    if (forgotForm) {
        forgotForm.addEventListener("submit", function (e) {
            clearErrors("forgotForm");
            const email = document.getElementById("forgotEmail").value.trim();
            const newPassword = document.getElementById("newPassword").value.trim();
            const confirmPassword = document.getElementById("confirmPassword").value.trim();
            let isValid = true;

            if (email === "") {
                showFieldError("forgotEmail", "forgotEmailError", "Email is required");
                isValid = false;
            }
            if (newPassword === "") {
                showFieldError("newPassword", "newPasswordError", "New password is required");
                isValid = false;
            } else if (newPassword.length < 6) {
                showFieldError("newPassword", "newPasswordError", "Password must be minimum 6 characters");
                isValid = false;
            }
            if (confirmPassword === "") {
                showFieldError("confirmPassword", "confirmPasswordError", "Please confirm your password");
                isValid = false;
            } else if (newPassword !== confirmPassword) {
                showFieldError("confirmPassword", "confirmPasswordError", "Passwords do not match");
                isValid = false;
            }

            if (!isValid) {
                e.preventDefault();
            }
        });
    }
});