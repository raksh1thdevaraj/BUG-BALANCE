# Coding Standards — BugBalance

## Backend (Java 21 / Spring Boot 3)
1. **Clean Object Design**: Prefer explicit getters, setters, constructors, and builder patterns or record classes for immutable DTOs to ensure 100% reliable compilation on Java 21 LTS without Lombok annotation processor quirks.
2. **DTO & Response Wrapping**: All REST controllers must wrap responses in standard `ApiResponse<T>` objects (`ApiResponse.success(data)` or `ApiResponse.error(message)`).
3. **Validation**: Use Jakarta Bean Validation (`@NotBlank`, `@Email`, `@NotNull`, `@Valid`) on request DTOs.
4. **Exception Handling**: Global exception handling via `GlobalExceptionHandler` converting domain and validation exceptions to HTTP 400/401/403/500 `ApiResponse` JSON bodies.

## Frontend (React 18 / TypeScript / Tailwind CSS)
1. **Type Safety**: Define explicit TypeScript interfaces matching backend DTOs in `src/types/`.
2. **Async State Management**: Use TanStack React Query (`useQuery`, `useMutation`) for server data fetching, loading spinners, and error states.
3. **UI Theme Discipline**: Use dark-on-light neutral palette (slate grays). Reserve accent color (indigo/teal) strictly for recommendation/scoring elements so algorithm outputs visually stand out.
4. **Component State**: Keep form state managed locally (React Hook Form). Never store transient state in global windows or array mutations.
