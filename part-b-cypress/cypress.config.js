const { defineConfig } = require('cypress');

module.exports = defineConfig({
  e2e: {
    // Base URL allows tests to use cy.visit('/') instead of repeating the full URL
    baseUrl: 'https://www.saucedemo.com',

    // Keep desktop viewport consistent across local runs and headless CI runs
    viewportWidth: 1280,
    viewportHeight: 720,

    // Store screenshots on failure and disable video to keep the repository lightweight
    screenshotOnRunFailure: true,
    video: false,

    // Standard SauceDemo page load timeout
    defaultCommandTimeout: 10000,
    pageLoadTimeout: 60000,

    // Explicitly point to our E2E spec files (Task 1 and Task 2 are in separate folders)
    specPattern: 'cypress/e2e/**/*.cy.js',
    supportFile: 'cypress/support/e2e.js',

    setupNodeEvents(on, config) {
      // No extra plugins required for this project
      return config;
    },
  },
});
