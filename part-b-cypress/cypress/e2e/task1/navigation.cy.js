// Task 1 - Navigation Test Cases (Functional Testing)
// Website under test: https://www.saucedemo.com

describe('Task 1: Navigation Tests', () => {
  it('Navigation Test 1: Click the shopping cart link and verify the Cart page opens', () => {
    // Log in first so we start on the Products page
    cy.visit('/');
    cy.get('[data-test="username"]').type('standard_user');
    cy.get('[data-test="password"]').type('secret_sauce');
    cy.get('[data-test="login-button"]').click();

    // Click the shopping cart icon in the header navigation bar
    cy.get('.shopping_cart_link').click();

    // Assert the URL and visible heading match the Cart page
    cy.url().should('include', '/cart.html');
    cy.get('.title').should('be.visible').and('have.text', 'Your Cart');
  });

  it('Navigation Test 2: Visit 2 different pages in sequence and verify each heading', () => {
    // Log in and land on Page 1: Products (inventory)
    cy.visit('/');
    cy.get('[data-test="username"]').type('standard_user');
    cy.get('[data-test="password"]').type('secret_sauce');
    cy.get('[data-test="login-button"]').click();

    // Assert Page 1 heading
    cy.url().should('include', '/inventory.html');
    cy.get('.title').should('be.visible').and('have.text', 'Products');

    // Navigate to Page 2: Product Detail page for Sauce Labs Backpack
    cy.get('[data-test="item-4-title-link"]').click();
    cy.url().should('include', '/inventory-item.html');
    cy.get('[data-test="inventory-item-name"]')
      .should('be.visible')
      .and('have.text', 'Sauce Labs Backpack');

    // Navigate to Page 3: Cart page
    cy.get('.shopping_cart_link').click();
    cy.url().should('include', '/cart.html');
    cy.get('.title').should('be.visible').and('have.text', 'Your Cart');
  });
});
