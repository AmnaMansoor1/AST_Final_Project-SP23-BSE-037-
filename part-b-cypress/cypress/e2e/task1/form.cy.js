// Task 1 - Form Test Case (Functional Testing)
// Website under test: https://www.saucedemo.com

describe('Task 1: Checkout Form Test', () => {
  it('Form Test 1: Fill out the checkout form, submit it, and confirm the order', () => {
    // Log in to SauceDemo
    cy.visit('/');
    cy.get('[data-test="username"]').type('standard_user');
    cy.get('[data-test="password"]').type('secret_sauce');
    cy.get('[data-test="login-button"]').click();

    // Add a product to the cart and go to Checkout
    cy.get('[data-test="add-to-cart-sauce-labs-backpack"]').click();
    cy.get('.shopping_cart_link').click();
    cy.get('[data-test="checkout"]').click();

    // Verify we are on the Checkout Information form page
    cy.url().should('include', '/checkout-step-one.html');
    cy.get('.title').should('have.text', 'Checkout: Your Information');

    // Fill out the checkout form fields
    cy.get('[data-test="firstName"]').type('Ali');
    cy.get('[data-test="lastName"]').type('Ahmed');
    cy.get('[data-test="postalCode"]').type('54000');

    // Submit the form
    cy.get('[data-test="continue"]').click();

    // Verify the overview page and complete the order
    cy.url().should('include', '/checkout-step-two.html');
    cy.get('.title').should('have.text', 'Checkout: Overview');
    cy.get('[data-test="finish"]').click();

    // Assert the order confirmation message is displayed
    cy.url().should('include', '/checkout-complete.html');
    cy.get('[data-test="complete-header"]')
      .should('be.visible')
      .and('have.text', 'Thank you for your order!');
  });
});
