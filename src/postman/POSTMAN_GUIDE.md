# Run the API tests in Postman

Use this guide with `Lost-And-Found-Backend.postman_collection.json` and `Lost-And-Found-Backend.postman_environment.json` in this folder. The collection follows the actual routes and request DTOs in the Java code. It captures item IDs and JWTs from responses and checks expected status codes and response fields.

## A. Prepare a safe local test run

1. Install JDK 21 and start MySQL. Confirm the database connection configured for this application works. Use a local disposable database and data; the app uses Hibernate `ddl-auto=update`.
2. Start the API in IntelliJ or PowerShell from the repository root:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

3. Wait until Spring Boot reports that the application started. The API base URL in the supplied environment is `http://localhost:8080/api/v1`.
4. In Postman, select **Import**, import both JSON files, then select the **Lost and Found Local** environment.
5. Set `testEmail` to an email inbox you can access. Each complete account test uses one email and duplicate signup deliberately reuses it. After a successful run, choose a new email before rerunning signup because the existing email correctly returns 409.
6. Set `testPassword` to a disposable password that satisfies `UserSignupDto` validation. Use the same value for sign-in.
7. Save the environment and check that `baseUrl` ends with `/api/v1` (the request URLs already append `/auth`, `/lost-items`, and similar routes).

## B. Run the ordered user tests

Run the requests in collection order, one at a time. Don’t use **Run collection** across either OTP step: Postman cannot read the email code automatically, and the API intentionally does not return OTPs in its response.

1. **Signup - valid user (201)** creates a disabled, unverified user and sends a verification email. Check the Postman test results pass.
2. **Signup - duplicate email (409)** verifies duplicate protection using the same email.
3. **Signup - invalid email (400)** verifies DTO validation.
4. Wait for the account verification email. Copy its six-digit code into environment variable `otp`. Run **Verify signup OTP (200)**.
5. Run **Verify signup OTP - reused code (400)**. This confirms a consumed code cannot be reused.
6. Run **Signin - valid credentials (202)**. Wait for the new sign-in OTP email; it is a different code.
7. Replace `otp` with that new code, then run **Verify signin OTP (200)**. The response script saves the token as `jwt`.
8. Run the remaining requests in order. The lost and found create requests save their returned IDs as `lostId` and `foundId`; later requests use those variables.

Expected behavior covered by the included sequence:

- Signup success, duplicate email, invalid email, valid/consumed OTP, successful two-step signin.
- Protected item creation without a token (401) and with a token (201).
- Lost and found create, read by ID, list, allowed partial update, unsupported field rejection, and owner delete.
- Public unified search and found-item search, plus invalid unified search type.
- Regular user denied admin API access (403).
- Deleted lost item is reported as missing (404).

Each request has Postman Tests assertions. Open the **Test Results** tab after every request; continue only when the expected assertions pass. A failure means stop there and use the response body and server log to diagnose it before moving on. Some server failures return a 500 when a request encounters an unhandled condition; do not treat that as a passing result.

## C. Admin tests (separate setup)

Signup always creates a `USER`; there is no public admin-creation route. The ordinary user created above should therefore receive 403 from `/admin/users`. To test successful admin operations, use a disposable local database only and promote a separate verified test account using your database client. The exact column name can vary based on the existing schema migration; inspect the `users` table first and set its admin flag/role consistently with the `User` entity and `CustomUserDetailsService` (`isAdmin=true` is what grants `ROLE_ADMIN`). Do not promote an account in production.

Then add these requests to a separate Postman folder or run them manually in this order:

1. `POST {{baseUrl}}/auth/signin`, JSON `{"email":"{{adminEmail}}","password":"{{adminPassword}}"}`; expect **202**.
2. Copy the admin sign-in OTP from email into `adminOtp`.
3. `POST {{baseUrl}}/auth/verify-signin-otp`, JSON `{"email":"{{adminEmail}}","otp_code":"{{adminOtp}}"}`; expect **200**, then save the `token` response field as `adminJwt`.
4. `GET {{baseUrl}}/admin/users`, header `Authorization: Bearer {{adminJwt}}`; expect **200** and confirm no user object's `password` field is present.
5. `GET {{baseUrl}}/admin/reports`, same header; expect **200** with user/item totals.
6. `PATCH {{baseUrl}}/admin/items/{{lostId}}`, JSON `{"type":"lost","status":"claimed"}`; expect **200**. Then `GET {{baseUrl}}/lost-items/{{lostId}}` and confirm `status` is `claimed`.
7. `PATCH {{baseUrl}}/admin/users/{{targetUserId}}`, JSON `{"is_banned":true}`; expect **200**. If you ban the regular test user, it cannot sign in again until you unban it, so perform this last and use a separate account.

Admin item status accepts `pending`, `active`, `claimed`, `rejected`, or `approved` (`approved` is saved as `active`). The request DTO uses `type` and `status`. Admin routes require both a valid JWT and admin authority.

## D. Reset for another run

Clear the generated `jwt`, `adminJwt`, `lostId`, and `foundId` values from the environment, select a new unique `testEmail`, and rerun signup. If an earlier run stopped halfway, use a new email or remove that disposable test user in the local database. OTP codes expire after 15 minutes. Do not paste live JWTs, passwords, or OTPs into shared workspaces or commit them.

## Notes on coverage and current API limits

The user sequence is automated in this collection. Email OTP entry and successful admin setup require manual steps because the application has no test-only OTP endpoint and public signup cannot create admins. The collection tests the actual API contract; it does not change production behavior to expose security codes. Ownership denial across two different users and admin ban/unban lifecycle are additional useful cases that require a second account, so they are not part of the single-account ordered run.
