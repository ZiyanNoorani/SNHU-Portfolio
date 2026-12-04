const mongoose = require('mongoose');
const Trip = require('../models/travlr'); // Register model
const Model = mongoose.model('trips');

// GET: /trips - lists all the trips
// Regardless of outcome, response must include HTML status code
// and JSON message to the requesting client
const tripsList = async (req, res) => {
    try {
        const q = await Model
            .find({}) // No filter, return all records
            .exec();

        // Uncomment the following line to show results of query
        // on the console
        // console.log(q);

        if (!q) { // Database returned no data
            return res
                .status(404)
                .json({ message: 'No trips found' });
        }

        // An empty collection is still a valid list, so it returns 200 []
        return res // Return resulting trip list
            .status(200)
            .json(q);
    } catch (err) { // Database or connection error
        return res
            .status(500)
            .json({ message: 'Error retrieving trips', error: err.message });
    }
};

// GET: /trips/:tripCode - lists a single trip
// Regardless of outcome, response must include HTML status code
// and JSON message to the requesting client
const tripsFindByCode = async (req, res) => {
    try {
        const q = await Model
            .find({ 'code': req.params.tripCode }) // Return single record
            .exec();

        // Uncomment the following line to show results of query
        // on the console
        // console.log(q);

        if (!q || q.length === 0) { // No trip matches that code
            return res
                .status(404)
                .json({ message: `Trip not found: ${req.params.tripCode}` });
        }

        return res // Return resulting trip
            .status(200)
            .json(q);
    } catch (err) { // Database or connection error
        return res
            .status(500)
            .json({ message: 'Error retrieving trip', error: err.message });
    }
};

// POST: /trips - Adds a new Trip
// Regardless of outcome, response must include HTML status code
// and JSON message to the requesting client
const tripsAddTrip = async (req, res) => {
    try {
        const newTrip = new Trip({
            code: req.body.code,
            name: req.body.name,
            length: req.body.length,
            start: req.body.start,
            resort: req.body.resort,
            perPerson: req.body.perPerson,
            image: req.body.image,
            description: req.body.description
        });

        const q = await newTrip.save();

        // Uncomment the following line to show results of operation
        // on the console
        // console.log(q);

        return res // Return new trip
            .status(201)
            .json(q);
    } catch (err) {
        // Missing required fields fail schema validation
        const status = err.name === 'ValidationError' ? 400 : 500;
        return res
            .status(status)
            .json({ message: 'Error adding trip', error: err.message });
    }
};

// PUT: /trips/:tripCode - Updates a Trip
// Regardless of outcome, response must include HTML status code
// and JSON message to the requesting client
const tripsUpdateTrip = async (req, res) => {
    // Uncomment for debugging
    // console.log(req.params);
    // console.log(req.body);

    try {
        const q = await Model
            .findOneAndUpdate(
                { 'code': req.params.tripCode },
                {
                    code: req.body.code,
                    name: req.body.name,
                    length: req.body.length,
                    start: req.body.start,
                    resort: req.body.resort,
                    perPerson: req.body.perPerson,
                    image: req.body.image,
                    description: req.body.description
                },
                { returnDocument: 'after', runValidators: true } // return the updated record
            )
            .exec();

        if (!q) { // No trip matches that code
            return res
                .status(404)
                .json({ message: `Trip not found: ${req.params.tripCode}` });
        }

        // Uncomment the following line to show results of operation
        // on the console
        // console.log(q);

        return res // Return resulting updated trip
            .status(201)
            .json(q);
    } catch (err) {
        const status = err.name === 'ValidationError' ? 400 : 500;
        return res
            .status(status)
            .json({ message: 'Error updating trip', error: err.message });
    }
};

// DELETE: /trips/:tripCode - Deletes a Trip
// Regardless of outcome, response must include HTML status code
// and JSON message to the requesting client
const tripsDeleteTrip = async (req, res) => {
    try {
        const q = await Model
            .findOneAndDelete({ 'code': req.params.tripCode })
            .exec();

        if (!q) { // No trip matches that code
            return res
                .status(404)
                .json({ message: `Trip not found: ${req.params.tripCode}` });
        }

        return res // Return the trip that was removed
            .status(200)
            .json(q);
    } catch (err) {
        return res
            .status(500)
            .json({ message: 'Error deleting trip', error: err.message });
    }
};

module.exports = {
    tripsList,
    tripsFindByCode,
    tripsAddTrip,
    tripsUpdateTrip,
    tripsDeleteTrip
};
