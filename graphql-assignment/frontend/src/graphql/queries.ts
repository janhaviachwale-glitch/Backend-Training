import { gql } from "@apollo/client";

export type LoginResponse = {
  login: {
    token: string;
    user: {
      id: string;
      email: string;
    };
  };
};

export type LoginVariables = {
  email: string;
  password: string;
};

export type ProtectedDataResponse = {
  getProtectedData: {
    id: string;
    title: string;
    description: string;
  }[];
};

export const LOGIN_MUTATION = gql`
  mutation Login($email: String!, $password: String!) {
    login(email: $email, password: $password) {
      token
      user {
        id
        email
      }
    }
  }
`;

export const GET_PROTECTED_DATA = gql`
  query GetProtectedData {
    getProtectedData {
      id
      title
      description
    }
  }
`;
