const mongoose = require('mongoose');
const passport = require('passport');
const User = require('../models/user');

// POST: /register - creates a user and returns a JWT
// Regardless of outcome, response must include HTML status code
// and JSON message to the requesting client
const register = async (req, res) => {
    // Validate message to ensure that all parameters are present
    if (!req.body.name || !req.body.email || !req.body.password) {
        return res
            .status(400)
            .json({ "message": "All fields required" });
    }

    try {
        const user = new User({
            name: req.body.name,    // Set User name
            email: req.body.email   // Set e-mail address
        });
        user.setPassword(req.body.password); // Set user password (hash + salt)
        await user.save();

        // Return new user token in the same { token } shape as /login
        const token = user.generateJWT();
        return res
            .status(200)
            .json({ token });
    } catch (err) {
        if (err.code === 11000) { // Unique index on email was violated
            return res
                .status(409)
                .json({ "message": "A user with that email already exists" });
        }
        return res // Validation or database error
            .status(400)
            .json({ "message": "Error registering user", "error": err.message });
    }
};

// POST: /login - checks credentials and returns a JWT
const login = (req, res) => {
    // Validate message to ensure that email and password are present.
    if (!req.body.email || !req.body.password) {
        return res
            .status(400)
            .json({ "message": "All fields required" });
    }

    // Delegate authentication to passport module
    passport.authenticate('local', (err, user, info) => {
        if (err) {
            // Error in Authentication Process
            return res
                .status(500)
                .json(err);
        }

        if (user) { // Auth succeeded - generate JWT and return to caller
            const token = user.generateJWT();
            res
                .status(200)
                .json({ token });
        } else { // Auth failed return error
            res
                .status(401)
                .json(info);
        }
    })(req, res);
};

// Export methods that drive endpoints.
module.exports = {
    register,
    login
};
