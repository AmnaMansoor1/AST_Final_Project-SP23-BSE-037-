// Task 1 - Login Test Cases (Functional Testing)
// Website under test: https://www.saucedemo.com

describe('Task 1: Login Tests', () => {
  it('Login Test 1: Valid username and password lands on the Products dashboard', () => {
    // Visit the SauceDemo login page (uses baseUrl from cypress.config.js)
    cy.visit('/');

    // Enter valid credentials
    cy.get('[data-test="username"]').type('standard_user');
    cy.get('[data-test="password"]').type('secret_sauce');
    cy.get('[data-test="login-button"]').click();

    // Assert the user lands on the inventory/home page
    cy.url().should('include', '/inventory.html');
    cy.get('.title').should('be.visible').and('have.text', 'Products');
  });

  it('Login Test 2: Incorrect password shows an authentication error message', () => {
    cy.visit('/');

    // Enter valid username with an incorrect password
    cy.get('[data-test="username"]').type('standard_user');
    cy.get('[data-test="password"]').type('wrong_password');
    cy.get('[data-test="login-button"]').click();

    // Assert the error banner appears with the expected message
    cy.get('[data-test="error"]')
      .should('be.visible')
      .and(
        'contain.text',
        'Username and password do not match any user in this service'
      );
  });

  it('Login Test 3: Empty username and password shows a validation message', () => {
    cy.visit('/');

    // Leave both inputs empty and click Login
    cy.get('[data-test="login-button"]').click();

    // Assert the required-field validation message is shown
    cy.get('[data-test="error"]')
      .should('be.visible')
      .and('have.text', 'Epic sadface: Username is required');
  });
});
