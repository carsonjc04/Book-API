# Book API - Backend Engineering Assignment

Simple Spring Boot REST API for managing books with full CRUD and advanced query support.

## Tech Stack
- Java 17
- Spring Boot 3
- Maven

## How to Run
1. Open terminal in this project folder.
2. Run:
   - `mvn spring-boot:run`
3. Base URL:
   - `http://localhost:8080`

## API Endpoints

### 1) Get all books
- **Method:** `GET`
- **URL:** `/api/books`

### 2) Get book by ID
- **Method:** `GET`
- **URL:** `/api/books/{id}`

### 3) Create book
- **Method:** `POST`
- **URL:** `/api/books`
- **Body (JSON):**
```json
{
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "genre": "Software Engineering",
  "publishedYear": 2008
}
```

### 4) Update book (full update)
- **Method:** `PUT`
- **URL:** `/api/books/{id}`
- **Body (JSON):**
```json
{
  "title": "Refactoring",
  "author": "Martin Fowler",
  "genre": "Software Engineering",
  "publishedYear": 2018
}
```

### 5) Partial update book
- **Method:** `PATCH`
- **URL:** `/api/books/{id}`
- **Body (JSON example):**
```json
{
  "genre": "Computer Science",
  "publishedYear": 2009
}
```

### 6) Delete book
- **Method:** `DELETE`
- **URL:** `/api/books/{id}`

### 7) Get books with pagination
- **Method:** `GET`
- **URL:** `/api/books/page?page=0&size=5`

### 8) Advanced search (filter + sort + pagination)
- **Method:** `GET`
- **URL:** `/api/books/search`
- **Query Parameters (all optional except page/size defaults):**
  - `title` (contains, case-insensitive)
  - `author` (contains, case-insensitive)
  - `genre` (contains, case-insensitive)
  - `minYear` (integer)
  - `maxYear` (integer)
  - `sortBy` = `id | title | author | genre | publishedYear`
  - `sortDir` = `asc | desc`
  - `page` (default `0`)
  - `size` (default `10`)
- **Example:**
  - `/api/books/search?author=martin&minYear=2000&sortBy=title&sortDir=asc&page=0&size=5`

The endpoint processes data in this order:
1. Filter
2. Sort
3. Paginate

## Postman Screenshots (Required)
Add screenshots for each endpoint result in this section before submitting your repo URL:

1. GET all books  
2. GET book by ID  
3. POST create book  
4. PUT update book  
5. PATCH partial update  
6. DELETE book  
7. GET with pagination  
8. GET advanced filter/sort/pagination

## Notes
- Data is stored in-memory using a `ConcurrentHashMap` (no database required for this assignment).
- IDs are auto-generated.
