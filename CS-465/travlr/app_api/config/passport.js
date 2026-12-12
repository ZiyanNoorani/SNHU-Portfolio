const passport = require('passport');
const LocalStrategy = require('passport-local').Strategy;
const mongoose = require('mongoose');
const Users = require('../models/user');
const User = mongoose.model('users');

// Local strategy: look the user up by email, then check the password
// against the stored hash. done(null, false, info) means the login failed.
passport.use(
    new LocalStrategy(
        {
            usernameField: 'email'
        },
        async (username, password, done) => {
            try {
                const q = await User.findOne({ email: username }).exec();
                if (!q) {
                    return done(null, false, {
                        message: 'Incorrect username.'
                    });
                }
                if (!q.validPassword(password)) {
                    return done(null, false, {
                        message: 'Incorrect password.'
                    });
                }
                return done(null, q);
            } catch (err) { // Database or connection error
                return done(err);
            }
        }
    )
);
