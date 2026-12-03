const eventEmitter = require('../events/eventEmitter');

eventEmitter.on('user.registered', (user) => {
  const timestamp = new Date().toISOString();

  console.log(
    `Logging: New user ${user.name} signed up at ${timestamp}`
  );
});

console.log('Audit Service subscribed to user.registered');
