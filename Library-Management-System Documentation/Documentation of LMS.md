# Documentation of Library Management System (LMS)

## API Documentation

### Base URL
```
http://localhost:8080
```

### Authentication

#### Register Normal User
**POST** `/auth/registerNormalUser`

**Request Body:**
```json
{
    "username": "string",
    "email": "string",
    "password": "string"
}
```

#### Login
**POST** `/auth/login`

**Request Body:**
```json
{
    "username": "string",
    "password": "string"
}
```

**Response:**
```json
{
    "token": "string",
    "username": "string",
    "roles": ["string"]
}
```

### Authorization
All protected endpoints require a JWT token in the Authorization header:
```
Authorization: Bearer <token>
```

### Books API

#### Get All Books
**GET** `/api/books/getallbooks`

**Access:** Public

#### Get Book by ID
**GET** `/api/books/getbookbyid/{id}`

**Access:** Public

#### Add Book (Admin Only)
**POST** `/api/books/addbook`

**Request Body:**
```json
{
    "title": "string",
    "author": "string",
    "isbn": "string",
    "quantity": "integer",
    "isAvailable": "boolean"
}
```

#### Update Book (Admin Only)
**PUT** `/api/books/update/{id}`

**Request Body:** Same as Add Book

#### Delete Book (Admin Only)
**DELETE** `/api/books/deletebook/{id}`

### Borrow Records API

#### Borrow a Book
**POST** `/issuerecords/borrowTheBook/{bookId}`

**Access:** Authenticated Users

#### Return a Book
**POST** `/issuerecords/returnTheBook/{borrowRecordId}`

**Access:** Authenticated Users

### Admin API

#### Register Admin User (Admin Only)
**POST** `/admin/registerAdminUser`

**Request Body:**
```json
{
    "username": "string",
    "email": "string",
    "password": "string"
}
```

### Error Responses
The API may return the following error status codes:

- **400 Bad Request**: Invalid input
- **401 Unauthorized**: Missing or invalid authentication
- **403 Forbidden**: Insufficient permissions
- **404 Not Found**: Resource not found
- **500 Internal Server Error**: Server error

### Models

#### Book
```json
{
    "id": "long",
    "title": "string",
    "author": "string",
    "isbn": "string",
    "quantity": "integer",
    "isAvailable": "boolean"
}
```

#### BorrowRecord
```json
{
    "id": "long",
    "user": "User",
    "book": "Book",
    "borrowDate": "LocalDate",
    "dueDate": "LocalDate",
    "returnDate": "LocalDate",
    "isReturned": "boolean"
}
```

#### User
```json
{
    "id": "long",
    "name": "string",
    "email": "string",
    "roles": ["string"]
}
```

### Security
- All non-auth endpoints require JWT authentication
- Admin endpoints require `ROLE_ADMIN`
- Regular endpoints require `ROLE_USER`
- JWT tokens expire after 24 hours