# Library Management System — Flow Control

Purpose: describe request/response and UI flow so frontend developers can implement screens and state transitions reliably.

---

## 1. Global rules
- Base URL: `http://localhost:8080`
- Authentication uses JWT. After login, frontend stores token (localStorage/sessionStorage).
- Attach header for protected requests:
  `Authorization: Bearer <token>`
- Token expires (24h). On 401, prompt re-login and clear stored token.
- Role-based UI: show admin actions if user.roles contains `ROLE_ADMIN`.

---

## 2. Authentication flow

1. Register (normal user)
   - UI: Register form -> POST `/auth/registerNormalUser`
   - Body: `{ username, email, password }`
   - Success: show login page / auto-login
   - Failure: show field errors (400)

2. Login
   - UI: Login form -> POST `/auth/login`
   - Body: `{ username, password }`
   - Response: `{ token, username, roles }`
   - Frontend actions:
     - Save token (localStorage/sessionStorage)
     - Save user info (username, roles)
     - Redirect to home/dashboard
   - Failure: show invalid credentials (401/400)

3. Token usage & refresh
   - No refresh endpoint — treat token as single-use until expiry.
   - On 401: clear token, redirect to login, show message.

---

## 3. Book list & detail flow

1. Load book list (public or protected depending on controller; treat as protected to be safe)
   - GET `/api/books/getallbooks`
   - On success: display grid/list with summary (id, title, author, quantity, availability)
   - On failure: show appropriate error

2. View book detail
   - GET `/api/books/getbookbyid/{id}`
   - Show full book info and available quantity
   - Provide action: Borrow (if available & user authenticated)

---

## 4. Admin book CRUD flow (ROLE_ADMIN)

1. Create new book
   - UI: Add book form -> POST `/api/books/addbook`
   - Body: `{ title, author, isbn, quantity, isAvailable }`
   - On success: refresh list, show success toast
   - On validation error: show field errors (400)

2. Update book
   - UI: Edit form -> PUT `/api/books/update/{id}`
   - Body: same as create
   - On success: update UI list, show success

3. Delete book
   - Action: DELETE `/api/books/deletebook/{id}`
   - Confirm dialog before request
   - On success: remove from UI list

Notes: Show/hide admin UI actions based on stored roles.

---

## 5. Borrow / Return flow

1. Borrow a book (user must be authenticated)
   - Action: Borrow on book detail -> POST `/issuerecords/borrowTheBook/{bookId}`
   - Server creates BorrowRecord, decrements book quantity
   - UI:
     - On success: show borrow confirmation and due date
     - Update book availability/quantity in UI
   - Errors:
     - 400 if not available
     - 401/403 if unauthenticated/forbidden

2. Return a book
   - Action: Return from user borrow list -> POST `/issuerecords/returnTheBook/{borrowRecordId}`
   - Server sets returnDate, marks isReturned, increments book quantity
   - UI: update borrow list and book list

3. User Borrow List
   - (If available) Build endpoint or use existing controller to list user's borrow records
   - Display borrowDate, dueDate, returnDate, status, and return action

---

## 6. Error handling & UI UX patterns
- 400: show validation messages beside fields
- 401: session expired — clear token, redirect to login with message
- 403: show forbidden message; hide admin actions by default
- 404: show "Not found" page or toast
- 500: show generic "Server error, try again later"
- Retry policy: for GET requests, allow one automatic retry for transient network errors

---

## 7. Frontend state model (suggested)

- auth:
  - token: string
  - user: { username, roles[] }
  - isAuthenticated: boolean

- books:
  - list: Book[]
  - currentBook: Book | null
  - loading, error

- borrowRecords:
  - list: BorrowRecord[]
  - loading, error

- ui:
  - notifications/toasts
  - modals / confirm dialogs

Persist token and user; keep rest in memory.

---

## 8. UI screens mapping

- Public:
  - Landing / Book list
  - Book detail (with Borrow button if auth)
  - Register / Login

- Authenticated (ROLE_USER):
  - Dashboard / My borrowed books
  - Book detail (Borrow)
  - Profile / Logout

- Admin (ROLE_ADMIN + USER):
  - Admin panel: Add / Edit / Delete books
  - User management (if implemented)
  - Same screens as authenticated

---

## 9. Quick endpoint reference (summary)

- POST /auth/registerNormalUser
- POST /auth/login
- GET  /api/books/getallbooks
- GET  /api/books/getbookbyid/{id}
- POST /api/books/addbook (admin)
- PUT  /api/books/update/{id} (admin)
- DELETE /api/books/deletebook/{id} (admin)
- POST /issuerecords/borrowTheBook/{bookId}
- POST /issuerecords/returnTheBook/{borrowRecordId}

---

## 10. Example request (borrow)
Headers:
- Authorization: `Bearer <token>`
- Content-Type: `application/json`

Request:
- POST `/issuerecords/borrowTheBook/123`

Response:
- 200: `{ "id": 456, "book": {...}, "user": {...}, "borrowDate": "2025-10-22", "dueDate": "2025-11-05", "isReturned": false }`

---

Save this file as `FLOW_CONTROL.md` in the project root and share with frontend developers. It contains the state, screens, and request flow needed to implement the UI.
```// filepath: /home/robin/SpringBoot Projects/library-management-system/FLOW_CONTROL.md

# Library Management System — Flow Control

Purpose: describe request/response and UI flow so frontend developers can implement screens and state transitions reliably.

---

## 1. Global rules
- Base URL: `http://localhost:8080`
- Authentication uses JWT. After login, frontend stores token (localStorage/sessionStorage).
- Attach header for protected requests:
  `Authorization: Bearer <token>`
- Token expires (24h). On 401, prompt re-login and clear stored token.
- Role-based UI: show admin actions if user.roles contains `ROLE_ADMIN`.

---

## 2. Authentication flow

1. Register (normal user)
   - UI: Register form -> POST `/auth/registerNormalUser`
   - Body: `{ username, email, password }`
   - Success: show login page / auto-login
   - Failure: show field errors (400)

2. Login
   - UI: Login form -> POST `/auth/login`
   - Body: `{ username, password }`
   - Response: `{ token, username, roles }`
   - Frontend actions:
     - Save token (localStorage/sessionStorage)
     - Save user info (username, roles)
     - Redirect to home/dashboard
   - Failure: show invalid credentials (401/400)

3. Token usage & refresh
   - No refresh endpoint — treat token as single-use until expiry.
   - On 401: clear token, redirect to login, show message.

---

## 3. Book list & detail flow

1. Load book list (public or protected depending on controller; treat as protected to be safe)
   - GET `/api/books/getallbooks`
   - On success: display grid/list with summary (id, title, author, quantity, availability)
   - On failure: show appropriate error

2. View book detail
   - GET `/api/books/getbookbyid/{id}`
   - Show full book info and available quantity
   - Provide action: Borrow (if available & user authenticated)

---

## 4. Admin book CRUD flow (ROLE_ADMIN)

1. Create new book
   - UI: Add book form -> POST `/api/books/addbook`
   - Body: `{ title, author, isbn, quantity, isAvailable }`
   - On success: refresh list, show success toast
   - On validation error: show field errors (400)

2. Update book
   - UI: Edit form -> PUT `/api/books/update/{id}`
   - Body: same as create
   - On success: update UI list, show success

3. Delete book
   - Action: DELETE `/api/books/deletebook/{id}`
   - Confirm dialog before request
   - On success: remove from UI list

Notes: Show/hide admin UI actions based on stored roles.

---

## 5. Borrow / Return flow

1. Borrow a book (user must be authenticated)
   - Action: Borrow on book detail -> POST `/issuerecords/borrowTheBook/{bookId}`
   - Server creates BorrowRecord, decrements book quantity
   - UI:
     - On success: show borrow confirmation and due date
     - Update book availability/quantity in UI
   - Errors:
     - 400 if not available
     - 401/403 if unauthenticated/forbidden

2. Return a book
   - Action: Return from user borrow list -> POST `/issuerecords/returnTheBook/{borrowRecordId}`
   - Server sets returnDate, marks isReturned, increments book quantity
   - UI: update borrow list and book list

3. User Borrow List
   - (If available) Build endpoint or use existing controller to list user's borrow records
   - Display borrowDate, dueDate, returnDate, status, and return action

---

## 6. Error handling & UI UX patterns
- 400: show validation messages beside fields
- 401: session expired — clear token, redirect to login with message
- 403: show forbidden message; hide admin actions by default
- 404: show "Not found" page or toast
- 500: show generic "Server error, try again later"
- Retry policy: for GET requests, allow one automatic retry for transient network errors

---

## 7. Frontend state model (suggested)

- auth:
  - token: string
  - user: { username, roles[] }
  - isAuthenticated: boolean

- books:
  - list: Book[]
  - currentBook: Book | null
  - loading, error

- borrowRecords:
  - list: BorrowRecord[]
  - loading, error

- ui:
  - notifications/toasts
  - modals / confirm dialogs

Persist token and user; keep rest in memory.

---

## 8. UI screens mapping

- Public:
  - Landing / Book list
  - Book detail (with Borrow button if auth)
  - Register / Login

- Authenticated (ROLE_USER):
  - Dashboard / My borrowed books
  - Book detail (Borrow)
  - Profile / Logout

- Admin (ROLE_ADMIN + USER):
  - Admin panel: Add / Edit / Delete books
  - User management (if implemented)
  - Same screens as authenticated

---

## 9. Quick endpoint reference (summary)

- POST /auth/registerNormalUser
- POST /auth/login
- GET  /api/books/getallbooks
- GET  /api/books/getbookbyid/{id}
- POST /api/books/addbook (admin)
- PUT  /api/books/update/{id} (admin)
- DELETE /api/books/deletebook/{id} (admin)
- POST /issuerecords/borrowTheBook/{bookId}
- POST /issuerecords/returnTheBook/{borrowRecordId}

---

## 10. Example request (borrow)
Headers:
- Authorization: `Bearer <token>`
- Content-Type: `application/json`

Request:
- POST `/issuerecords/borrowTheBook/123`

Response:
- 200: `{ "id": 456, "book": {...}, "user": {...}, "borrowDate": "2025-10-22", "dueDate": "2025-11-05", "isReturned": false }`

---

Save this file as `FLOW_CONTROL.md` in the project root and share with frontend developers. It contains the state, screens, and request flow needed to implement the UI.