// Task 2 - Assertions Practice & beforeEach Hook
// Demonstrates: beforeEach(), be.visible, have.text, have.attr, not.exist, not.be.visible

describe('Task 2: Assertion Practice', () => {
  // beforeEach runs before EVERY test in this describe block
  // so we don't have to repeat cy.visit('/') inside each test.
  beforeEach(() => {
    cy.visit('/');
  });

  it('Assertion 1 (be.visible): Login button is visible on the login page', () => {
    cy.get('[data-test="login-button"]').should('be.visible');
  });

  it('Assertion 2 (have.text): App branding header has exact text "Swag Labs"', () => {
    cy.get('.login_logo').should('have.text', 'Swag Labs');
  });

  it('Assertion 3 (have.attr): Username input has placeholder attribute "Username"', () => {
    cy.get('[data-test="username"]').should('have.attr', 'placeholder', 'Username');
  });

  it('Negative Assertion 1 (not.exist): Error banner does not exist before any failed login', () => {
    // Before submitting invalid credentials, the error element is not in the DOM at all
    cy.get('[data-test="error"]').should('not.exist');
  });

  it('Negative Assertion 2 (not.exist): Cart badge does not exist on an empty cart after login', () => {
    // Use our custom login command defined in cypress/support/commands.js
    cy.login('standard_user', 'secret_sauce');

    // Empty cart should not show a numeric badge icon
    cy.get('.shopping_cart_badge').should('not.exist');
  });

  it('Negative Assertion 3 (not.be.visible): Sidebar navigation menu is hidden by default', () => {
    cy.login('standard_user', 'secret_sauce');

    // The menu container exists in the DOM but is hidden until the burger icon is clicked
    cy.get('.bm-menu-wrap').should('not.be.visible');
  });
});
