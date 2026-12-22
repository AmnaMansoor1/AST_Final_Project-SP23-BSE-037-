# Part C — DVWA SQL Injection Testing

## 1. Project Overview

This part of the Automated Software Testing lab project focuses on penetration testing using the Damn Vulnerable Web Application (DVWA).

The objective was to investigate SQL Injection vulnerabilities at the **High security level** using non-blind (UNION-based) and blind (Boolean-based) techniques in a controlled local environment.

The practical exercise involved inspecting PHP source code, identifying the database structure, testing SQL injection behaviour, extracting information through Boolean responses, demonstrating UNION-based result combination, and evaluating password-hash security.

**All testing was conducted against my own local DVWA installation.**

## 2. Tools and Technologies

| Tool / Technology | Purpose |
|---|---|
| DVWA | Intentionally vulnerable web application |
| XAMPP | Local Apache and MariaDB environment |
| PHP | Application-side query construction |
| MariaDB 10.4.32 | Database management system |
| phpMyAdmin | Database inspection and schema enumeration |
| Google Chrome | Accessing DVWA and phpMyAdmin |
| CrackStation | Offline password-hash analysis |

## 3. Environment Configuration

| Configuration | Value |
|---|---|
| Application | DVWA |
| Local URL | http://localhost/DVWA/ |
| Security Level | High |
| DBMS | MariaDB |
| DBMS Version | 10.4.32 |
| Current Database | dvwa |
| Database Administration | phpMyAdmin |

The DVWA application was accessed through the local XAMPP environment. Apache and MySQL services were started through the XAMPP Control Panel.

The SQL Injection module was configured to use High security throughout the practical investigation.

## 4. Tasks Performed

### Stage 1 — Access Mapping

Inspected the High-security SQL Injection source file:

`vulnerabilities/sqli/source/high.php`

Identified that the application retrieves the supplied ID from the PHP session using `$_SESSION['id']`.

The value is subsequently inserted into an SQL query selecting `first_name` and `last_name` from the `users` table.

Compared the input mechanisms and query handling of Low, Medium and High security levels.

### Stage 2 — Confirm Injectability

Investigated the behaviour of the SQL Injection module using:

- Normal input.
- A quote-based probe.
- Boolean conditions that evaluate to true or false.

Observed changes in the application's response to determine whether user-controlled input affected SQL query evaluation.

### Stage 3 — Determine the Column Count

Inspected the original SQL SELECT statement and identified its two output columns:

1. `first_name`
2. `last_name`

Studied how SQL UNION combines results from SELECT statements and why both statements must return the same number of columns with compatible data types.

A harmless UNION demonstration was also performed in phpMyAdmin.

### Stage 4 — Identify the Back End

Executed a database metadata query in phpMyAdmin using:

- `VERSION()`
- `@@version_comment`
- `DATABASE()`

The database server was identified as MariaDB 10.4.32.

The active database was confirmed as `dvwa` after selecting it in phpMyAdmin.

### Stage 5 — Schema Enumeration

Used MariaDB's `information_schema` metadata to inspect the database structure.

The following four tables were identified:

1. `access_log`
2. `guestbook`
3. `security_log`
4. `users`

The `information_schema.columns` metadata was used to inspect the columns and data types of the `users` table.

The username and password-hash fields were identified as `user` and `password`, respectively.

### Stage 6 — Boolean-Based Blind Extraction

Used the SQL Injection (Blind) module at High security.

The objective was to determine the length of the admin password hash without directly displaying its value.

Boolean conditions were used to compare the hash length against different numerical thresholds. The application returned either:

- `User ID exists in the database.`
- `User ID is MISSING from the database.`

The following sequence was observed:

| Test | Condition | Response |
|---|---|---|
| 1 | Hash length greater than 16 | TRUE |
| 2 | Hash length greater than 32 | FALSE |
| 3 | Hash length greater than 24 | TRUE |
| 4 | Hash length greater than 28 | TRUE |
| 5 | Hash length greater than 30 | TRUE |
| 6 | Hash length greater than 31 | TRUE |
| 7 | Hash length equals 32 | TRUE |

The results established that the admin password hash was exactly **32 characters long**.

This demonstrated Boolean-based Blind SQL Injection because the information was inferred from application responses rather than displayed directly.

### Stage 7 — UNION-Based Extraction

Investigated UNION-based SQL Injection using the normal SQL Injection module.

The original query returned two columns: `first_name` and `last_name`. The corresponding fields identified in the users table were `user` and `password`.

The UNION operation combined results from two SELECT statements with compatible column structures. The application displayed the additional results through its existing first-name and surname output fields.

The local DVWA results displayed five distinct usernames and their corresponding password hashes.

### Stage 8 — Offline Password Hash Cracking

Used CrackStation to analyse three distinct password hashes obtained from the local DVWA users table.

All three tested hashes were identified as MD5 and successfully recovered.

| Username | Hashing Algorithm | Recovered Password |
|---|---|---|
| admin | MD5 | password |
| gordonb | MD5 | abc123 |
| 1337 | MD5 | charley |

The results demonstrated that common and predictable passwords stored using unsalted MD5 can be recovered through dictionary-based and precomputed hash lookup techniques.

Three out of three tested hashes were successfully cracked.

## 5. Answers to the Assignment Questions

### Q1. Why does High security change where your input is sent, and why does that matter for how you attack it?

In DVWA, the input mechanism changes at different security levels.

- **Low:** The application retrieves the ID directly through `$_REQUEST['id']`, allowing it to receive input through GET or POST.
- **Medium:** The application retrieves the ID using `$_POST['id']` and applies `mysqli_real_escape_string()` to escape certain special characters before inserting the value into the SQL query.
- **High:** The application obtains the ID from `$_SESSION['id']` instead of directly reading it from a GET or POST parameter on the main SQL Injection page.

At High security, the user enters the ID through a separate popup. The popup sends the value using POST, and PHP stores it in the session. The main `high.php` page retrieves this value using `$id = $_SESSION['id']`.

This matters because the input must first reach the PHP session before it is used by the main SQL query. Simply changing a URL parameter does not necessarily change the value used by the query.

However, session storage does not automatically make input safe. In the inspected High-security source, the session value is still inserted directly into the SQL statement without escaping or parameterized queries. Therefore, the application retains an SQL injection vulnerability.

### Q2. What is the difference between SQL comment styles `--` and `#`? Which one worked here, and why?

MariaDB supports both `#` and `--` as single-line SQL comment styles.

- **Hash comment (`#`):** Everything following the hash character is treated as a comment until the end of the line.
- **Double-dash comment (`--`):** Everything following two hyphens is treated as a comment until the end of the line. In MariaDB, whitespace or a control character must follow the two hyphens.

In my DVWA experiment, the double-dash comment style `-- -` worked successfully. The whitespace following the two hyphens satisfies MariaDB's comment syntax requirement.

Comments were relevant because the original PHP query appends additional SQL text, including `LIMIT 1`, after the supplied input. The comment prevents the remaining SQL text from being interpreted as part of the query.

My earlier attempt produced a syntax error because I included a semicolon that prematurely terminated the statement while the application was still appending its original SQL.

Both comment styles are supported by MariaDB, but `-- -` was the style successfully demonstrated in my experiment.

### Q3. What does information_schema give you access to, and why is it useful during injection?

`information_schema` is a special system database in MariaDB that contains metadata describing the databases and their structures.

It provides information about:

- Available databases.
- Tables inside databases.
- Columns inside tables.
- Column data types.
- Table and column properties.
- Database constraints and other structural information.

For this assignment, I used `information_schema.tables` to identify the tables belonging to the `dvwa` database and `information_schema.columns` to inspect the columns of the `users` table.

My investigation identified four tables in the DVWA database:

1. `access_log`
2. `guestbook`
3. `security_log`
4. `users`

I also identified the `user` and `password` columns in the `users` table.

`information_schema` is useful because it allows database structure to be investigated rather than assuming table and column names from memory. It provides metadata about the database without requiring the tester to guess the schema.

### Q4. Why is UNION-based injection only possible once you know the exact column count?

The SQL UNION operator combines the results of two or more SELECT statements into a single result set.

For UNION to work, both SELECT statements must return the same number of columns. Their corresponding columns must also have compatible data types.

In my DVWA application, the original query was:

`SELECT first_name, last_name FROM users WHERE user_id = '$id' LIMIT 1;`

The original query returns two columns:

1. `first_name`
2. `last_name`

The additional SELECT statement used the two fields `user` and `password`, which also return two columns.

Therefore, both SELECT statements had matching column counts and compatible text data types.

Knowing the exact column count is important because a mismatch between the two SELECT statements causes the UNION operation to fail.

My experiment demonstrated that the combined result still contained two columns, not four. UNION combines the rows vertically rather than placing the columns side by side.

### Q5. Why did you need a blind technique at all in Stage 6, if UNION-based extraction was eventually possible in Stage 7?

Blind SQL injection was necessary because Stage 6 specifically required extracting information without displaying the actual database value or relying on detailed database error messages.

In my Stage 6 experiment, I used Boolean-based conditions to investigate the length of the admin password hash.

The application did not display the hash length directly. Instead, it returned one of two responses:

- `User ID exists in the database.`
- `User ID is MISSING from the database.`

By observing these responses to different conditions, I narrowed down the possible hash length until I established that it was 32 characters.

This demonstrated Boolean-based Blind SQL Injection, in which information is inferred from changes in the application's response.

In Stage 7, I used the normal SQL Injection module, which displayed query results through its first-name and surname output fields. This provided a visible output channel for demonstrating UNION-based extraction.

Therefore, both techniques were important because they demonstrate different situations:

- Blind SQL injection is useful when the application does not directly display the results of an injected query.
- UNION-based SQL injection is useful when query results can be reflected in the application's response.

### Q6. What hashing algorithm does DVWA use for passwords, and what makes it weak?

The password hashes in my DVWA users table were identified as MD5 by CrackStation.

The hashes contained 32 hexadecimal characters, consistent with MD5's 128-bit digest representation.

I tested three distinct password hashes and obtained the following results:

| Username | Hashing algorithm | Recovered password |
|---|---|---|
| admin | MD5 | password |
| gordonb | MD5 | abc123 |
| 1337 | MD5 | charley |

All three tested hashes were successfully cracked.

MD5 is weak for password storage because it was designed as a fast general-purpose hashing algorithm rather than a password-hashing algorithm.

Its main weaknesses include:

1. **High processing speed:** MD5 calculates hashes very quickly, allowing attackers to test large numbers of password guesses.
2. **Lack of a built-in unique salt:** Unsalted hashes can be compared against precomputed hash databases and lookup tables.
3. **Weak protection against dictionary attacks:** Common passwords can be recovered quickly when their hashes are already available in lookup resources.

A more secure password-storage approach should use dedicated password-hashing algorithms such as Argon2id, bcrypt, scrypt or PBKDF2, with unique salts and appropriately configured computational costs.

My experiment demonstrated that weak password choices combined with fast, unsalted MD5 hashing make stored passwords easier to recover.

## 6. Key Findings

The practical investigation demonstrated the following:

- The High-security SQL Injection implementation used session-based input.
- The inspected SQL query directly incorporated the session value rather than using parameterized SQL.
- The database contained four identified tables.
- The database server was MariaDB 10.4.32.
- The original SQL query returned two columns.
- Boolean-based testing established an admin hash length of 32 characters.
- UNION demonstrated the combination of compatible SELECT result sets.
- Three distinct MD5 password hashes were successfully recovered.
- The use of weak, unsalted MD5 hashes creates significant password-storage security risks.

## 7. Evidence and Screenshots

Screenshots and supporting evidence are stored in the `screenshots/` directory.

Suggested evidence organization:

```text
part-c-dvwa/
│
├── README.md
├
│
└── screenshots/
    ├── part-c-dvwa/screenshots/1337_cracked_hash.png/
    ├── part-c-dvwa/screenshots/False_condition.png
    ├── part-c-dvwa/screenshots/First_cracked_hash.png
    ├── part-c-dvwa/screenshots/gordonb_cracked_hash.png
    ├── part-c-dvwa/screenshots/high_php_source.png
    ├── part-c-dvwa/screenshots/high_security.png
    |── part-c-dvwa/screenshots/popup_for_input.png
    |──part-c-dvwa/screenshots/stage2_normal_input.png
    |──part-c-dvwa/screenshots/stage2_quote_probe.png
    |──part-c-dvwa/screenshots/stage4.png
    |──part-c-dvwa/screenshots/Stage5.png
    |──part-c-dvwa/screenshots/Stage6_false.png
    |--part-c-dvwa/screenshots/Stage7_payload.png
    |--part-c-dvwa/screenshots/total_col.png



```

The detailed findings document contains the recorded queries, observations and results from the practical stages.

## 8. Conclusion

This project demonstrated SQL Injection vulnerabilities and database security weaknesses in a deliberately vulnerable local application.

The investigation covered source-code inspection, input-handling differences across security levels, database identification, schema enumeration, Boolean-based blind testing, UNION-based result combination and offline password-hash analysis.

The findings highlight the importance of parameterized SQL queries, secure input handling, proper database permissions and modern password-hashing algorithms.

All experiments were performed within the local DVWA training environment for educational purposes.