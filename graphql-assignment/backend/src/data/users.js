const bcrypt = require("bcryptjs");

const users = [
  {
    id: "1",
    email: "student@example.com",
    password: bcrypt.hashSync("password123", 10),
  },
];

module.exports = users;
