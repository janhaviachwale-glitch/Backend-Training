const eventEmitter = require('../events/eventEmitter');

eventEmitter.on('user.registered', (user) => {
  console.log(
    `Sending Welcome Email to ${user.name} (${user.email})`
  );
});

console.log('Email Service subscribed to user.registered');
