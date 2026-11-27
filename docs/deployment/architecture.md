# System Architecture

## 1. Overview

The User Management System is a full-stack web application designed to manage user accounts, roles, authentication, and user invitations.

The application consists of a Next.js frontend that communicates with a Java Spring Boot REST API. The backend handles business logic, authentication, authorization, and data persistence using a PostgreSQL database.

The system provides the following core capabilities:

- **User Management:** Create, retrieve, update, and delete user accounts.
- **Authentication:** Authenticate users using JWT access and refresh tokens.
- **Authorization:** Enforce role-based access control for administrative and standard user operations.
- **User Invitations:** Allow administrators to generate invitations for new users to join the system.

The application is structured to separate frontend presentation, backend business logic, and data persistence responsibilities.

## 2. System Architecture

### 2.1 High-Level Architecture

The application follows a client-server architecture consisting of a Next.js frontend, a Spring Boot REST API backend, and a PostgreSQL database.

The frontend communicates with the backend through HTTP requests using Axios. The backend processes incoming requests, applies business logic and security rules, and interacts with the PostgreSQL database through Spring Data JPA.

The backend is organized using a layered architecture that separates request handling, business logic, and data persistence responsibilities.

The frontend and backend are independently deployed applications that communicate through the REST API.

### 2.2 Request Flow

The application follows a request-response flow between the frontend and backend.

1. **User Interaction:** The user interacts with the frontend to perform an operation.
2. **HTTP Request:** The frontend sends an HTTP request to the appropriate backend REST API endpoint.
3. **Controller Layer:** The request is received by a controller, which handles the incoming request and delegates the operation to the appropriate service.
4. **Service Layer:** The service processes the business logic and communicates with the repository layer when database operations are required.
5. **Repository Layer:** The repository handles database interactions and returns the results to the service.
6. **Response Processing:** The service returns the results to the controller, which constructs an HTTP response.
7. **Frontend Response:** The backend sends the HTTP response to the frontend, which processes the result and updates the user interface as needed.

## 3. Frontend Architecture

### 3.1 Technology Stack

The frontend uses the following technologies and libraries:

| Technology | Purpose |
|---|---|
| Next.js 15 | React framework for the frontend application. |
| React 19 | Component-based UI development. |
| TypeScript | Static typing for application code. |
| Material UI (MUI) | Prebuilt UI components, including MUI DataGrid for tabular data. |
| Axios | HTTP client for communicating with the backend REST API. |
| React Hook Form | Form state management and submission handling. |
| Zod | Schema-based form validation. |
| React Context | Shared authentication state through AuthContext. |
| Jest | Frontend unit testing. |
| React Testing Library | Testing React components and user interactions. |
| Mock Service Worker (MSW) | Mocking HTTP requests during tests. |
| ESLint | Static code analysis and linting. |
| Prettier | Code formatting. |

### 3.2 Application Structure

The frontend source code is organized into separate directories based on their responsibilities.

The `app` directory uses the Next.js App Router, where the directory structure determines the application's URL routes. Each route contains a `page.tsx` file that defines the page, while `layout.tsx` files provide shared layouts for nested routes.

The `components` directory contains reusable UI components used throughout the application. These include form components for login, user registration, user editing, and invitations, as well as dashboard components such as the users table, header, and sidebar.

Other directories separate shared application functionality and supporting code:

- **`context`:** Contains the authentication context used to share authentication state across components.
- **`lib`:** Contains shared utilities and API communication code.
- **`mocks`:** Contains mock configurations used when testing frontend API interactions.
- **`schemas`:** Contains Zod validation schemas for authentication, user management, and invitations.
- **`types`:** Contains shared TypeScript type definitions for users and user-related requests.
- **`tests`:** Contains frontend tests organized into separate `unit` and `integration` directories.

This organization separates page routing, reusable UI components, shared application logic, validation, and testing into distinct areas of the frontend.

### 3.3 API Communication

The frontend communicates with the Spring Boot backend through Axios using a custom-configured Axios instance.

The Axios instance centralizes the backend API configuration and includes request and response interceptors to handle authentication.

**Request Interceptor**

Before an outgoing request is sent, the request interceptor checks for an access token in memory. If one is available, it attaches the token to the request's `Authorization` header using the Bearer token format.

**Response Interceptor**

The response interceptor handles access token updates and token renewal:

- **Access Token Updates:** Extracts access tokens from the `Authorization` header of responses and updates the token stored in memory.
- **Token Refresh:** When an API request receives a `401 Unauthorized` response, the interceptor attempts to obtain a new access token by calling the backend's refresh-token endpoint.
- **Request Retry:** If the refresh request succeeds, the interceptor updates the in-memory access token and retries the original request with the new token. A retry flag prevents the same request from being retried repeatedly if it fails again.
- **Refresh Failure:** Errors from the refresh-token endpoint are allowed to propagate rather than triggering another refresh attempt.

The Axios instance is configured with `withCredentials: true`, allowing the browser to include the HttpOnly refresh-token cookie when communicating with the backend. The frontend does not need to access the refresh token directly.

## 4. Backend Architecture

### 4.1 Layered Architecture

The backend follows a layered architecture that separates application responsibilities into three primary layers:

- **Controller Layer:** Handles incoming HTTP requests, processes request input, and returns HTTP responses.
- **Service Layer:** Contains business logic and coordinates application operations.
- **Repository Layer:** Handles data access and communication with the PostgreSQL database through Spring Data JPA.

Separating these responsibilities makes the application easier to maintain, understand, and test.
Changes to one layer can often be made without requiring corresponding changes throughout the other layers.

The layers interact through dependency injection. The application uses constructor injection to provide dependencies between components, allowing Spring to manage their lifecycle and wiring.

### 4.2 Controller Layer

The controller layer defines the backend REST API endpoints and handles incoming HTTP requests.

Controllers are responsible for:

- **Request Handling:** Define API endpoints and receive requests routed to them by Spring MVC.
- **Request Validation:** Use `@Valid` on request DTO parameters to trigger validation of incoming data based on constraints defined in the DTOs.
- **Request Processing:** Delegate application operations and business logic to the appropriate service layer methods.
- **Response Handling:** Return response data and appropriate HTTP status codes to the client.

The controllers use Spring MVC annotations such as `@RestController`, `@GetMapping`, `@PostMapping`, `@PutMapping`, and `@DeleteMapping` to define the API endpoints.

By keeping business logic in the service layer, controllers remain focused on handling HTTP requests and responses.

### 4.3 Service Layer

The service layer contains the application's business logic and coordinates operations between the controller and repository layers.

Services are responsible for:

- **Business Logic:** Implement application operations, such as creating users and processing invitations.
- **Repository Coordination:** Call one or more repositories to retrieve or persist data as required by an operation.
- **Business Rule Enforcement:** Apply application-specific rules and checks, such as verifying that an invitation exists, has not expired, and has not already been used.
- **Entity-to-DTO Mapping:** Convert database entities into DTOs before returning data to the controller.
- **Transaction Management:** Use Spring's `@Transactional` annotation to manage database transactions for service operations.
- **Exception Propagation:** Throw exceptions when operations cannot be completed. These exceptions are handled by the application's global exception handler.

Keeping business logic and data-related operations in the service layer allows controllers to remain focused on handling HTTP requests and responses.

### 4.4 Repository Layer

The repository layer handles data access and communication with the PostgreSQL database through Spring Data JPA.

The application defines three repository interfaces:

- `UserRepository`
- `RoleRepository`
- `InvitationRepository`

Each repository extends Spring Data JPA's `JpaRepository` interface, which provides standard CRUD operations for its associated entity without requiring those operations to be implemented manually.

The repositories also support custom data retrieval through query methods and the `@Query` annotation.
Spring Data JPA can derive queries from repository method names or execute explicitly defined queries.

This abstraction allows the service layer to perform database operations through repository methods without directly managing SQL statements or database connectivity.

### 4.5 Data Transfer Objects (DTOs)

The application uses Data Transfer Objects (DTOs) to define the structure of data exchanged between the frontend and backend.

DTOs serve several purposes:

- **Data Representation:** Define the fields and structure of request and response data for different application operations.
- **Encapsulation:** Separate the API's data representation from the underlying database entities, reducing coupling between the API and persistence layers.
- **Sensitive Data Protection:** Control which entity fields are exposed to the frontend. For example, user response DTOs exclude sensitive information such as password hashes.
- **Input Validation:** Request DTOs use Jakarta Bean Validation annotations, such as `@NotBlank`, `@Size`, and `@Min`, to define constraints on incoming data.

The application uses separate request and response DTOs for operations such as user management and invitations.
This allows the data accepted by the backend to differ from the data returned to the frontend.

### 4.6 Exception Handling

The backend uses centralized exception handling through a global exception handler implemented with Spring's `@RestControllerAdvice` and `@ExceptionHandler` annotations.

The global exception handler provides the following benefits:

- **Centralized Error Handling:** Handles exceptions from across the application in one location rather than requiring individual controllers to implement their own exception-handling logic.
- **Reduced Code Duplication:** Common exception-handling behavior is implemented once and reused throughout the application.
- **Consistent Error Responses:** Converts exceptions into structured error responses with appropriate HTTP status codes.

The application also defines custom exception classes to represent specific application errors, allowing exceptions to be handled according to their purpose.

This approach keeps exception-handling logic separate from the controllers and service layer while providing consistent error responses to the frontend.

## 5. Authentication Architecture

### 5.1 Login Flow

The login process uses Spring Security to authenticate user credentials and generate JWT access and refresh tokens.

1. **Credential Submission:** The user submits their username and password through the login form. React Hook Form and Zod handle frontend form validation.
2. **Login Request:** Axios sends the credentials to the backend's `POST /auth/login` endpoint.
3. **Authentication:** The authentication service delegates credential verification to Spring Security's `AuthenticationManager`, which uses a configured `DaoAuthenticationProvider`.
4. **User Retrieval:** The `DaoAuthenticationProvider` uses the application's `UserDetailsService` implementation to retrieve the user's information from the PostgreSQL database.
5. **Password Verification:** The provider uses the configured `PasswordEncoder` to verify the submitted password against the stored BCrypt password hash.
6. **Token Generation:** After successful authentication, the backend generates a JWT access token and refresh token.
7. **Authentication Response:** The backend returns the access token in the `Authorization` response header, the refresh token in an HttpOnly cookie, and user information in the response body.
8. **Frontend Token Storage:** The Axios response interceptor extracts the access token from the response header and stores it in memory for subsequent API requests.

### 5.2 Access Token Validation

The backend validates access tokens using a custom `JwtAuthenticationFilter` integrated into the Spring Security filter chain.

When an authenticated request arrives, the filter performs the following steps:

1. **Token Extraction:** The filter examines the request's `Authorization` header for a Bearer token. If present, it extracts the JWT.
2. **Token Validation:** The filter passes the token to the `JwtService`, which validates the token's signature and expiration.
3. **Digital Signature Verification:** Access tokens are signed using RSA. The backend uses its RSA public key to verify the signature created with the corresponding private key. This ensures the token has not been modified since it was issued and was signed by a holder of the private key.
4. **Authentication Conversion:** Once validated, the JWT is passed to the configured `JwtAuthenticationConverter`, which creates a Spring Security authentication object using the token's subject as the user's identity and its roles claim to establish the user's authorities.
The `JwtGrantedAuthoritiesConverter` extracts the roles and prefixes them with `ROLE_` to create Spring Security authorities.
5. **Security Context:** The resulting authentication object is placed into Spring Security's `SecurityContextHolder`. This makes the authenticated user's information available to Spring Security when processing the request and enforcing authorization rules.

If the token is missing or invalid, the request cannot establish an authenticated user through this filter. Protected endpoints require valid authentication.

### 5.3 Refresh Token Flow

The application uses refresh tokens to obtain new access tokens when the current access token expires, without requiring the user to log in again.

**Frontend Refresh Handling**

When an API request receives a `401 Unauthorized` response, the Axios response interceptor attempts to refresh the user's tokens.

1. **Refresh Attempt:** The interceptor checks whether the original request has already been retried and whether the failed request originated from the refresh-token endpoint. If it is already a refresh request, the error is allowed to propagate. Otherwise, the interceptor sets a retry flag and initiates a refresh request.
2. **Refresh Request:** Axios sends a request to `POST /auth/refresh-token`. The browser automatically includes the HttpOnly refresh-token cookie.
3. **Successful Refresh:** If the backend successfully refreshes the tokens, the response interceptor updates the access token stored in memory and retries the original API request using the new access token.
4. **Failed Refresh:** If the refresh request fails, the frontend clears the in-memory access token and propagates the error.

**Backend Refresh Processing**

When the backend receives a refresh request, it:

1. Extracts the refresh token from the incoming cookie.
2. Uses the `JwtService` to decode the token and extract its claims.
3. Retrieves the username from the token's subject claim.
4. Checks whether the token has expired or has a missing expiration value.
5. Retrieves the user's information through the user service.
6. Generates a new access token and refresh token.
7. Returns the new access token in the `Authorization` response header and sets the new refresh token in the HttpOnly cookie.

A new refresh token is generated each time a refresh request succeeds, replacing the previous cookie.

### 5.4 Logout Flow

The logout process clears the user's authentication state on both the backend and frontend.

1. **Logout Request:** The frontend sends a `POST /auth/logout` request to the backend.
2. **Refresh Cookie Removal:** The backend responds with an expired refresh-token cookie by setting its `Max-Age` to zero, instructing the browser to remove the stored cookie.
3. **Access Token Removal:** The frontend clears the access token from its in-memory storage.
4. **Authentication State Cleanup:** The frontend clears the authenticated user's information from `AuthContext`.
5. **Redirect:** The user is redirected to the login page.

Since refresh tokens are self-contained JWTs and are not stored server-side, logout removes the browser's stored refresh token but does not invalidate previously copied refresh tokens.

## 6. Authorization Architecture

### 6.1 Role-Based Access Control

The application implements Role-Based Access Control (RBAC) using two defined roles: `ADMIN` and `USER`.

Each role has different permissions based on its responsibilities:

- **ADMIN:** Has full CRUD access to user management operations and can create user invitations.
- **USER:** Has read-only access to the user records. Users cannot create, update, or delete user accounts, or create invitations.

The frontend uses the authenticated user's role to control which UI components and actions are displayed.
Administrative functionality is hidden from users without the required permissions.

The backend independently enforces authorization rules to ensure that access restrictions cannot be bypassed by sending requests directly to the API.

### 6.2 Endpoint Authorization

The backend uses Spring Security request matchers to define authorization rules for individual API endpoints. These rules determine whether an endpoint is publicly accessible, requires authentication, or requires a specific role.

The following table summarizes the endpoint authorization rules:

| Endpoint | Authorization       |
|---|---------------------|
| `POST /auth/login` | Public              |
| `POST /auth/refresh-token` | Public              |
| `GET /auth/me` | Authenticated users |
| `POST /auth/logout` | Public              |
| `GET /users` | ADMIN and USER      |
| `GET /users/{id}` | ADMIN and USER      |
| `POST /users` | ADMIN only          |
| `PUT /users/{id}` | ADMIN only          |
| `DELETE /users/{id}` | ADMIN only          |
| `POST /invitations` | ADMIN only          |
| `GET /invitations/validate` | Public              |

These authorization rules are enforced by Spring Security on incoming requests, independently of the frontend's role-based UI restrictions.

## 7. Database Architecture

### 7.1 Entity Relationships

The database contains the following entity relationships:

- **User–Role (Many-to-Many):** A user can be assigned multiple roles, and each role can be assigned to multiple users. This relationship is implemented using a junction table that associates users with their assigned roles.
- **Invitation–Role (Many-to-One):** Each invitation is associated with a single role, while a role can be associated with multiple invitations. The relationship is maintained through a foreign key in the invitation table referencing the role.

### 7.2 Entity Descriptions

#### User

Represents an account in the system and stores the user's account information, authentication credentials, creation timestamp, and assigned roles.

| Field | Description |
|---|---|
| `id` | Unique identifier for the user. |
| `username` | User's username. |
| `password` | Stores the user's BCrypt password hash. |
| `email` | User's email address. |
| `createdAt` | Timestamp indicating when the account was created. |
| `authorities` | Set of roles assigned to the user. Supports the many-to-many relationship with the `Role` entity. |

#### Role

Represents an authorization role that can be assigned to users and invitations. The role's authority determines the permissions granted within the application.

| Field | Description |
|---|---|
| `id` | Unique identifier for the role. |
| `authority` | Name of the role, such as `ADMIN` or `USER`. |

#### Invitation

Represents an invitation sent to a prospective user to complete the registration process. Administrators create invitations, which generate a registration link that allows the recipient to provide their username and password and create an account. The invitation stores the recipient's email address, assigned role, and information used to validate the invitation's expiration and usage status.

| Field | Description |
|---|---|
| `id` | Unique identifier for the invitation. |
| `email` | Email address associated with the invitation. |
| `token` | Unique token used to validate the invitation. |
| `role` | Role assigned to the invited user upon registration. |
| `createdAt` | Timestamp indicating when the invitation was created. |
| `expiresAt` | Timestamp indicating when the invitation expires. |
| `used` | Indicates whether the invitation has already been used. |

## 8. Design Decisions

This section describes selected design decisions made during the development of the User Management System and the reasoning behind them.

### 8.1 JWT-Based Authentication

JWT-based authentication was selected because it is commonly used with REST APIs and supports stateless authentication. Unlike traditional session-based authentication, the backend does not need to maintain server-side session records for authenticated users. Instead, it validates the signature and expiration of incoming access tokens to establish authentication.

This approach reduces the need for server-side session storage and was also considered beneficial for potential production deployment costs.

### 8.2 Token Storage and Security

Access tokens are stored in memory on the frontend, while refresh tokens are stored in HttpOnly cookies. This approach helps reduce token exposure to client-side JavaScript, particularly by preventing JavaScript from directly accessing the refresh token.

The refresh-token cookie also uses the Secure attribute to restrict transmission to HTTPS connections and the SameSite attribute to help mitigate cross-site request forgery (CSRF) attacks.

### 8.3 Invitation-Based Registration

Invitation-based registration was introduced to extend the application's functionality beyond basic CRUD operations and improve the user creation workflow.

Originally, administrators had to manually enter all the details when creating a user account.
The invitation workflow allows administrators to generate an invitation link and share it with a prospective user, who can then provide their own registration details.

This reduces manual data entry for administrators while allowing them to control the email address and role associated with the invitation. Invitations are also designed to expire after seven days and can only be used once.

### 8.4 Spring Boot Backend Selection

Spring Boot was selected for the backend for two primary reasons:

- **Java familiarity:** Java was the most familiar programming language, having been used throughout my initial programming education and subsequent learning.
- **Professional relevance:** Research indicated that Spring Boot is commonly used in federal software development environments. Given the concentration of federal government technology work in the Washington, DC area, learning Spring Boot was considered a practical investment in preparation for a software development career.

### 8.5 Next.js Frontend Selection

Next.js was selected as the frontend framework after researching React-based technologies.
One factor influencing the decision was its support for server-side rendering (SSR), which can improve initial page loading performance and efficiency in certain scenarios.

The choice was also intended to provide experience with a framework used to build production web applications.

### 8.6 PostgreSQL Database Selection

PostgreSQL was selected after researching database technologies commonly used in professional software development environments.
The goal was to use a production-ready relational database that would provide experience with technology used in real-world applications.

PostgreSQL also offers scalability and the ability to support applications as their data and usage requirements grow, reducing the likelihood of needing to migrate to a different database as the application evolves.

### 8.7 Backend Hosting and Deployment Decisions

The backend deployment evolved through three hosting platforms as project requirements and hosting considerations changed.

- **Render:** Initially selected because it offered a free hosting option. However, its free hosting service could scale down during periods of inactivity, resulting in cold starts when a new request arrived. This negatively affected the demo experience because users had to wait for the backend to become available.
- **Amazon EC2:** The backend was moved to an EC2 virtual machine to avoid the cold starts experienced with Render. Keeping the virtual machine running continuously allowed the backend service to remain available without waiting for an instance to start after inactivity. This also provided an opportunity to gain hands-on experience with AWS.
- **Google Cloud Run:** After the AWS free trial ended, the backend was moved to Google Cloud Run. Its free usage allowances were sufficient for the application's relatively low resource consumption, allowing continued cloud deployment experience without requiring paid hosting.

These changes were primarily driven by hosting costs, application availability, demo experience, and the goal of gaining practical cloud deployment experience.

### 8.8 Project Scope and Requirements

The project originally began as a military logistics application intended to include inventory management and AI-based supply predictions.
User management was initially developed as a foundational component of that larger application, providing authentication and role-based permissions for different types of users.

The project scope was narrowed to focus on the User Management System as a standalone application.
The original concept was ambitious for a first independently developed full-stack project, particularly while learning new technologies, implementing testing practices, and applying professional software development processes.

Narrowing the scope made the project more manageable and allowed it to be completed as a portfolio project, providing an opportunity to begin pursuing software development opportunities sooner.

The original military logistics concept remains a potential future project that could be revisited with additional experience.