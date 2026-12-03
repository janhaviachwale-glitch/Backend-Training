const express = require('express');
const { randomUUID } = require('crypto');
const eventEmitter = require('../events/eventEmitter');

const router = express.Router();

router.post('/register', (req, res) => {
  const { name, email } = req.body;

  if (
    typeof name !== 'string' ||
    !name.trim() ||
    typeof email !== 'string' ||
    !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())
  ) {
    return res.status(400).json({
      message: 'Please provide a valid name and email address.'
    });
  }

  const user = {
    id: randomUUID(),
    name: name.trim(),
    email: email.trim()
  };

  // Send the API response without waiting for subscribers.
  res.status(201).json({
    message: 'User registered successfully!',
    user
  });

  // Publish the event after the response has been sent.
  setImmediate(() => {
    eventEmitter.emit('user.registered', user);
  });
});

module.exports = router;
