function showError(message) {
    alert(message);
}

/* LOGIN FORM */
const loginForm = document.getElementById("loginForm");

if (loginForm) {

    loginForm.addEventListener("submit", function (e) {

        e.preventDefault();

        const email = document.getElementById("loginEmail").value.trim();
        const password = document.getElementById("loginPassword").value.trim();

        if (email === "") {
            showError("Email is required");
            return;
        }

        if (password === "") {
            showError("Password is required");
            return;
        }

        if (password.length < 6) {
            showError("Password must be minimum 6 characters");
            return;
        }

        alert("Login Successful");
    });
}


/* SIGNUP FORM */
const signupForm = document.getElementById("signupForm");

if (signupForm) {

    signupForm.addEventListener("submit", function (e) {

        e.preventDefault();

        const name = document.getElementById("signupName").value.trim();
        const email = document.getElementById("signupEmail").value.trim();
        const password = document.getElementById("signupPassword").value.trim();
        const confirmPassword = document.getElementById("signupConfirmPassword").value.trim();

        if (name === "") {
            showError("Name is required");
            return;
        }

        if (email === "") {
            showError("Email is required");
            return;
        }

        if (password.length < 6) {
            showError("Password must be minimum 6 characters");
            return;
        }

        if (password !== confirmPassword) {
            showError("Passwords do not match");
            return;
        }

        alert("Signup Successful");
    });
}


/* FORGOT PASSWORD */
const forgotForm = document.getElementById("forgotForm");

if (forgotForm) {

    forgotForm.addEventListener("submit", function (e) {

        e.preventDefault();

        const email = document.getElementById("forgotEmail").value.trim();
        const newPassword = document.getElementById("newPassword").value.trim();
        const confirmPassword = document.getElementById("confirmNewPassword").value.trim();

        if (email === "") {
            showError("Email is required");
            return;
        }

        if (newPassword.length < 6) {
            showError("Password must be minimum 6 characters");
            return;
        }

        if (newPassword !== confirmPassword) {
            showError("Passwords do not match");
            return;
        }

        alert("Password Reset Successful");
    });
}