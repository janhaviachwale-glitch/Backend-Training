const bcrypt = require("bcryptjs");
const jwt = require("jsonwebtoken");
const users = require("../data/users");

const protectedData = [
  {
    id: "1",
    title: "Assignment",
    description: "This is protected assignment data.",
  },
  {
    id: "2",
    title: "Training",
    description: "This data is available only to logged-in users.",
  },
];

const resolvers = {
  Query: {
    getProtectedData: (_, __, { user }) => {
      if (!user) {
        throw new Error("You must be logged in to access this data.");
      }

      console.log("Protected data fetched from GraphQL server");

      return protectedData;
    },
  },

  Mutation: {
    login: async (_, { email, password }) => {
      const user = users.find((item) => item.email === email);

      if (!user || !(await bcrypt.compare(password, user.password))) {
        throw new Error("Invalid email or password.");
      }

      const token = jwt.sign(
        { id: user.id, email: user.email },
        process.env.JWT_SECRET,
        { expiresIn: "1h" }
      );

      return {
        token,
        user: {
          id: user.id,
          email: user.email,
        },
      };
    },
  },
};

module.exports = resolvers;
