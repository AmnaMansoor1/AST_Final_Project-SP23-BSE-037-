# Part B — Cypress End-to-End (E2E) Testing

Automated Software Testing (CSE482) Final Lab Project — **Part B**.

- **Framework:** Cypress 13
- **Application Under Test:** [SauceDemo](https://www.saucedemo.com)
- **Node.js Version:** 20+ (works with Node 18+)

---

## Project Structure

```text
part-b-cypress/
├── cypress/
│   ├── e2e/
│   │   ├── task1/
│   │   │   ├── login.cy.js               # Login Tests 1, 2, 3
│   │   │   ├── navigation.cy.js          # Navigation Tests 1, 2
│   │   │   └── form.cy.js                # Checkout Form Test 1
│   │   └── task2/
│   │       ├── assertions.cy.js          # beforeEach, visibility/text/attr & negative assertions
│   │       └── aliases-and-commands.cy.js # Aliases (.as/@) & custom cy.login() command
│   └── support/
│       ├── commands.js                   # Custom cy.login(username, password) command
│       └── e2e.js                        # Automatically loads commands.js before every spec
├── cypress.config.js                     # Cypress configuration (baseUrl, viewport, timeouts)
├── package.json                          # Node.js dependencies and npm scripts
└── README.md                             # Setup, execution commands, and viva notes
```

---

## Setup Instructions

Open a terminal inside the `part-b-cypress` folder:

```powershell
cd part-b-cypress
npm install
```

This installs Cypress locally as a `devDependency`.

---

## How to Run the Tests

### Run all tests (headless mode)
```powershell
npm test
# or
npm run cy:run
```

### Run only Task 1 specs
```powershell
npm run cy:run:task1
```

### Run only Task 2 specs
```powershell
npm run cy:run:task2
```

### Open Cypress interactive Test Runner (GUI)
```powershell
npm run cy:open
```

> **Windows / IDE Terminal Tip:** If Cypress fails to start with `bad option: --smoke-test`, the terminal has `ELECTRON_RUN_AS_NODE` set by the IDE. Clear it for the session and re-run:
> ```powershell
> Remove-Item Env:ELECTRON_RUN_AS_NODE -ErrorAction SilentlyContinue
> npm test
> ```

---

## Latest Test Run Results

Executed with `npm test` (`cypress run`, Cypress `13.17.0`, Electron `118` headless, Node `v20.18.0`):

| Spec File | Duration | Tests | Passing | Failing |
| --- | --- | --- | --- | --- |
| `task1/form.cy.js` | 00:03 | 1 | 1 | 0 |
| `task1/login.cy.js` | 00:03 | 3 | 3 | 0 |
| `task1/navigation.cy.js` | 00:03 | 2 | 2 | 0 |
| `task2/aliases-and-commands.cy.js` | 00:04 | 3 | 3 | 0 |
| `task2/assertions.cy.js` | 00:04 | 6 | 6 | 0 |
| **Total** | **00:18** | **15** | **15** | **0** |

---

## Reflection (Task 2 Requirement)

When running Cypress for the first time inside an Electron-based IDE terminal on Windows, Cypress failed to launch with a `bad option: --smoke-test` error. After investigating the error, I discovered that the IDE terminal sets the `ELECTRON_RUN_AS_NODE` environment variable, which forces `Cypress.exe` to behave like plain Node.js instead of a browser runner. Clearing `ELECTRON_RUN_AS_NODE` in PowerShell before running `npm test` resolved the issue immediately and allowed Cypress to verify its binary and run all 5 spec files cleanly. This also taught me to separate environment/runner issues from actual test code failures.

---

## What Task 1 Covers

All 6 required functional test cases against `https://www.saucedemo.com`:

| File | Test Case | What It Verifies |
| --- | --- | --- |
| `task1/login.cy.js` | Login Test 1 | Valid credentials (`standard_user` / `secret_sauce`) land on `/inventory.html` with heading `Products`. |
| `task1/login.cy.js` | Login Test 2 | Wrong password shows the authentication error message. |
| `task1/login.cy.js` | Login Test 3 | Empty username and password shows `"Epic sadface: Username is required"`. |
| `task1/navigation.cy.js` | Navigation Test 1 | Clicking the shopping cart link opens `/cart.html` with heading `Your Cart`. |
| `task1/navigation.cy.js` | Navigation Test 2 | Navigates across Products → Product Detail → Cart and verifies each URL and heading. |
| `task1/form.cy.js` | Form Test 1 | Fills out First Name, Last Name, Postal Code on Checkout, submits, finishes order, and asserts `"Thank you for your order!"`. |

---

## What Task 2 Covers

- **Assertions (`task2/assertions.cy.js`):**
  - `should('be.visible')` on the login button
  - `should('have.text', 'Swag Labs')` on the login logo
  - `should('have.attr', 'placeholder', 'Username')` on the username input
- **Negative Assertions (`task2/assertions.cy.js`):**
  - `should('not.exist')` on the error banner before invalid login
  - `should('not.exist')` on the cart badge when the cart is empty
  - `should('not.be.visible')` on the closed sidebar navigation menu (`.bm-menu-wrap`)
- **Aliases (`task2/aliases-and-commands.cy.js`):**
  - Saves elements with `.as('usernameInput')`, `.as('passwordInput')`, `.as('loginBtn')`, and `.as('addBackpackBtn')`
  - Reuses them later with `cy.get('@aliasName')`
- **Custom Command (`cypress/support/commands.js`):**
  - `cy.login(username, password)` encapsulates visiting `/`, typing credentials, and clicking login
  - Reused in both positive and negative tests
- **`beforeEach` Hook:**
  - Runs `cy.visit('/')` automatically before every `it()` block in both Task 2 spec files

---

## Viva Quick-Reference (Key Concepts)

- **`describe()` / `it()`:** `describe()` groups related test cases into a suite; `it()` defines a single test case.
- **`beforeEach()`:** Runs before every `it()` block in that file to reset starting state (e.g., visiting `/`) and avoid duplicating setup code.
- **`cy.visit()`, `cy.get()`, `.should()`:** `cy.visit()` opens a URL, `cy.get()` selects a DOM element using a CSS selector (like `[data-test="username"]`), and `.should()` asserts a condition while automatically retrying until it passes or times out.
- **`not.exist` vs `not.be.visible`:** `not.exist` means the element is completely absent from the DOM (e.g., no cart badge when empty). `not.be.visible` means the element exists in the DOM but is hidden via CSS or attributes (e.g., closed sidebar menu).
- **Aliases (`.as()` / `@`):** Save a Cypress selector/element reference so you can reuse it cleanly in later commands inside the same test without repeating long selectors.
- **Custom Commands (`Cypress.Commands.add`):** Reusable helper functions registered in `cypress/support/commands.js` (loaded automatically by `cypress/support/e2e.js`) so common workflows like login aren't copy-pasted across specs.
