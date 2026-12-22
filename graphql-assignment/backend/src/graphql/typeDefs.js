const { gql } = require("graphql-tag");

const typeDefs = gql`
  type User {
    id: ID!
    email: String!
  }

  type ProtectedData {
    id: ID!
    title: String!
    description: String!
  }

  type AuthPayload {
    token: String!
    user: User!
  }

  type Query {
    getProtectedData: [ProtectedData!]!
  }

  type Mutation {
    login(email: String!, password: String!): AuthPayload!
  }
`;

module.exports = typeDefs;