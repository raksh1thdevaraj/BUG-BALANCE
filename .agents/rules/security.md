# Security & Privacy Rules — BugBalance

## Authentication & Authorization
1. **Password Hashing**: Always store user passwords using BCrypt password encoder (`BCryptPasswordEncoder`). Plaintext passwords must never touch logs, storage, or responses.
2. **JWT Security**: Issue signed JWT bearer tokens with 2-hour expiration. Do not store tokens in `localStorage` to avoid XSS risk; store tokens in memory/React AuthContext state.
3. **Role-Based Access Control (RBAC)**:
   - `ADMIN`: User management, bulk issue ingestion, trigger evaluation runs, $\lambda$ configuration.
   - `TEAM_LEAD`: Browse queue, view recommendations, accept/override assignments, team workload dashboard.
   - `DEVELOPER`: View own assigned queue, own workload/expertise, update self-declared skills.
4. **Method Security**: Enforce `@PreAuthorize("hasRole('ADMIN')")` or `@PreAuthorize("hasRole('TEAM_LEAD')")` on protected service/controller methods.

## Environment Secrets Protection
- Secrets MUST NOT be hardcoded in Java source files, React code, or committed files.
- Use environment variables (`SPRING_DATASOURCE_PASSWORD`, `JWT_SECRET`).
- Always check that `.env` is listed in `.gitignore`.
