// Task 2 - Aliases & Custom Commands
// Demonstrates: .as('alias'), cy.get('@alias'), custom cy.login() command, and beforeEach()

describe('Task 2: Aliases and Custom Commands', () => {
  // Runs before each test in this file to open the app cleanly
  beforeEach(() => {
    cy.visit('/');
  });

  it('Alias Practice: Save input elements as aliases and reuse them with @alias', () => {
    // Store DOM elements as aliases so we can reuse them cleanly
    cy.get('[data-test="username"]').as('usernameInput');
    cy.get('[data-test="password"]').as('passwordInput');
    cy.get('[data-test="login-button"]').as('loginBtn');

    // Reuse the aliases to interact with and assert on the same elements
    cy.get('@usernameInput').type('standard_user');
    cy.get('@usernameInput').should('have.value', 'standard_user');

    cy.get('@passwordInput').type('secret_sauce');
    cy.get('@loginBtn').should('be.enabled').click();

    // Confirm navigation after clicking the aliased login button
    cy.url().should('include', '/inventory.html');
    cy.get('.title').should('have.text', 'Products');
  });

  it('Custom Command Practice: Log in using cy.login() instead of repeating steps', () => {
    // Calls our custom command from cypress/support/commands.js
    cy.login('standard_user', 'secret_sauce');

    // Verify login succeeded and Products page is displayed
    cy.url().should('include', '/inventory.html');
    cy.get('.title').should('be.visible').and('have.text', 'Products');

    // Add an item using an alias and verify the cart badge updates to 1
    cy.get('[data-test="add-to-cart-sauce-labs-backpack"]').as('addBackpackBtn');
    cy.get('@addBackpackBtn').should('be.visible').click();
    cy.get('.shopping_cart_badge').should('be.visible').and('have.text', '1');
  });

  it('Custom Command Negative Test: cy.login() with invalid credentials shows error', () => {
    // Reuse the same custom command to test a negative scenario
    cy.login('standard_user', 'invalid_password');

    cy.get('[data-test="error"]')
      .should('be.visible')
      .and('contain.text', 'Username and password do not match');
  });
});
