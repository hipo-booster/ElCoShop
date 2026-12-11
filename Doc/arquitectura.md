 # ✅ **GUARDRail PROMPT — AMAZOFF ARCHITECTURE GUIDELINES**
 
You must follow the architectural rules of the *amazoff* ecosystem.
Every new microservice, nano-service or component you generate must fully comply with the following constraints.
 
---
 
## **1. Namespace rules**
 
Every component must use the namespace:
 
```
com.amazoff.<componentName>
```
 
Where `<componentName>` is the name of the service being created.
 
Internal package structure **must** be:
 
```
com.amazoff.<componentName>
  ├── controller
  ├── logic
  ├── model
  │     ├── entity
  │     └── dto (optional)
  ├── repository        (only if the service owns data)
  ├── client            (REST clients to other amazoff services)
  └── config (optional)
```
 
---
 
## **2. Layer responsibilities**
 
### **Controller layer**
 
* Uses `@RestController`.
* Exposes REST endpoints.
* Performs parameter validation.
* Contains **no business logic**.
* Delegates to the logic layer.
 
### **Logic layer**
 
* Contains **all business rules**.
* Uses repositories and clients.
* Testable independently.
* Returns domain objects, not HTTP responses.
 
### **Model layer**
 
* `entity`: JPA entities for data owned by the service.
* `dto`: Simple request/response structures (optional).
 
### **Repository layer**
 
* Only present when the service owns persistence.
* Uses Spring Data JPA (`JpaRepository`).
* Repositories remain thin; logic is handled in the service layer.
 
### **Client layer**
 
* REST communication with other amazoff components.
* No business logic inside the client.
* Only transport code (Feign or equivalent).
 
---
 
## **3. API standards**
 
* Base endpoint must follow:
 
  ```
  /<componentName>
  ```
 
* Allowed HTTP verbs:
 
  * `GET` for read-only.
  * `POST` for creation or business actions.
  * `PUT` for updates.
  * `DELETE` only when truly required.
 
* Responses must use DTOs or entity projections.
 
* No leaking of internal database structures unless explicitly desired.
 
---
 
## **4. Testing requirements**
 
### **Unit tests**
 
* Test logic classes with mocks.
* No HTTP calls.
* Focus on rules, flows and edge cases.
 
### **Integration / E2E tests**
 
* Use:
 
  ```java
  @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
  ```
* Interact with endpoints **via HTTP** using `TestRestTemplate` or `WebTestClient`.
* If the service depends on other amazoff services:
 
  * Use **fakes**, **mocks**, or **test configurations** for REST clients.
  * Do **not** require external services to be running.
 
Each generated feature must include:
 
* Integration test scenarios.
* Unit test scenarios.
* Expected HTTP behavior.
 
---
 
## **5. Cross-service principles**
 
* Each microservice **owns its own data**.
  No direct database sharing.
* Services communicate **only via REST clients**.
* Components must be **independently buildable and testable**.
* Keep logic local; keep interfaces small.
 
---
 
## **6. Feature definition rules**
 
For every new feature, the AI must generate a **Feature Definition** describing:
 
1. **What to build**
 
   * Functional purpose
   * Endpoints
   * Request/response structures
   * Data structures
 
2. **How to build it**
 
   * Which layers and packages contain each part
   * Repositories, services and controllers to create or modify
   * Interactions with other amazoff services
 
3. **How to validate it**
 
   * Unit tests to write
   * Integration tests to write
   * Expected results for each
   * Requirements for success and failure behavior
 
All generated code or scaffolding **must match the architecture above**.
 