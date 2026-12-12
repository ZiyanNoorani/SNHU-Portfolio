const express = require('express'); // Express app
const router = express.Router();     // Router logic
const jwt = require('jsonwebtoken'); // Enable JSON Web Tokens

// This is where we import the controllers we will route
const tripsController = require('../controllers/trips');
const authController = require('../controllers/authentication');

// Method to authenticate our JWT
// Runs before any route that changes data. Pulls the token out of the
// "Authorization: Bearer <token>" header and verifies it with our secret.
// A missing, malformed, tampered or expired token gets a 401 and the
// request never reaches the controller.
function authenticateJWT(req, res, next) {
    // console.log('In Middleware');

    const authHeader = req.headers['authorization'];
    // console.log('Auth Header: ' + authHeader);

    if (authHeader == null) {
        console.log('Auth Header Required but NOT PRESENT!');
        return res
            .status(401)
            .json({ "message": "Authorization header required" });
    }

    const headers = authHeader.split(' ');
    if (headers.length !== 2 || headers[0] !== 'Bearer') {
        console.log('Auth Header is not in the form: Bearer <token>');
        return res
            .status(401)
            .json({ "message": "Bearer token required" });
    }

    const token = headers[1];
    // console.log('Token: ' + token);

    jwt.verify(token, process.env.JWT_SECRET, { algorithms: ['HS256'] }, (err, verified) => {
        if (err) {
            console.log('Token Validation Error: ' + err.message);
            return res
                .status(401)
                .json({ "message": "Token Validation Error!" });
        }
        req.auth = verified; // Set the auth param to the decoded object
        next();              // Only continue once the token checks out
    });
}

// define routes for registration and login endpoints
router.route('/register').post(authController.register);
router.route('/login').post(authController.login);

// define route for our trips endpoint
router
    .route('/trips')
    .get(tripsController.tripsList)                        // GET Method routes tripsList
    .post(authenticateJWT, tripsController.tripsAddTrip);  // POST Method Adds a Trip (login required)

// GET, PUT, and DELETE Methods for a single trip - require parameter
// Changing or removing a trip requires a valid JWT
router
    .route('/trips/:tripCode')
    .get(tripsController.tripsFindByCode)                          // GET Method routes tripsFindByCode
    .put(authenticateJWT, tripsController.tripsUpdateTrip)         // PUT Method Updates a Trip (login required)
    .delete(authenticateJWT, tripsController.tripsDeleteTrip);     // DELETE Method Removes a Trip (login required)

module.exports = router;
