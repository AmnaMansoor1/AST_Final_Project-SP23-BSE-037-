// ***********************************************
// Custom Cypress Commands
// Define reusable actions here so tests stay clean and DRY.
// Docs: https://on.cypress.io/custom-commands
// ***********************************************

/**
 * Logs into SauceDemo using the provided credentials.
 * Default values use SauceDemo's standard demo account if omitted.
 *
 * Usage:
 *   cy.login('standard_user', 'secret_sauce');
 *   cy.login('standard_user', 'wrong_password');
 */
Cypress.Commands.add('login', (username, password) => {
  cy.visit('/');

  if (username) {
    cy.get('[data-test="username"]').clear().type(username);
  }

  if (password) {
    cy.get('[data-test="password"]').clear().type(password);
  }

  cy.get('[data-test="login-button"]').click();
});
